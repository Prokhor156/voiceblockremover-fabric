package com.example.voiceblockremover.world;

import com.example.voiceblockremover.VoiceBlockRemoverMod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Удаляет запрещённые блоки строго в текущем сохранении мира:
 * - область не менее 256x256 блоков вокруг каждого игрока (минимум 8 чанков в каждую сторону = 17x17 = 272x272)
 * - от самого низа до самого верха мира (getBottomY .. getBottomY + getHeight)
 * - абсолютно все блоки (включая бедрок, жидкости, руды)
 * - автоматически вычищает новые чанки при загрузке
 */
public class BlockRemovalManager {
    private static final String SAVE_FILE_NAME = "voiceblockremover_banned.txt";
    private static final int CHUNKS_PER_TICK = 8;
    private static final int MIN_CHUNK_RADIUS = 8;

    private static final Set<Identifier> BANNED = new HashSet<>();
    private static final Deque<QueuedChunk> QUEUE = new ArrayDeque<>();
    private static final Set<QueuedChunk> QUEUED_SET = new HashSet<>();

    private record QueuedChunk(RegistryKey<World> dimension, ChunkPos chunkPos) {}

    public static void loadWorldData(MinecraftServer server) {
        BANNED.clear();
        QUEUE.clear();
        QUEUED_SET.clear();

        Path file = getSaveFile(server);
        if (!Files.exists(file)) return;

        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                Identifier id = Identifier.tryParse(trimmed);
                if (id != null) {
                    BANNED.add(id);
                }
            }
        } catch (IOException e) {
            VoiceBlockRemoverMod.LOGGER.error("Failed to read banned blocks list", e);
        }
    }

    private static void saveWorldData(MinecraftServer server) {
        Path file = getSaveFile(server);
        try {
            List<String> lines = BANNED.stream().map(Identifier::toString).sorted().toList();
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            VoiceBlockRemoverMod.LOGGER.error("Failed to save banned blocks list", e);
        }
    }

    private static Path getSaveFile(MinecraftServer server) {
        return server.getSavePath(WorldSavePath.ROOT).resolve(SAVE_FILE_NAME);
    }

    public static void clearRuntimeCache() {
        BANNED.clear();
        QUEUE.clear();
        QUEUED_SET.clear();
    }

    public static Set<Identifier> getBannedBlocks() {
        return Collections.unmodifiableSet(BANNED);
    }

    public static void clearBannedList(MinecraftServer server) {
        BANNED.clear();
        QUEUE.clear();
        QUEUED_SET.clear();
        saveWorldData(server);
    }

    private static void enqueue(QueuedChunk item) {
        if (QUEUED_SET.add(item)) {
            QUEUE.add(item);
        }
    }

    public static boolean banAndPurgeBlock(MinecraftServer server, Identifier blockId) {
        if (!Registries.BLOCK.containsId(blockId)) {
            return false;
        }
        Block block = Registries.BLOCK.get(blockId);
        if (block == Blocks.AIR) {
            return false;
        }

        boolean newlyAdded = BANNED.add(blockId);
        if (newlyAdded) {
            saveWorldData(server);
        }

        int radius = Math.max(MIN_CHUNK_RADIUS, server.getPlayerManager().getViewDistance() + 1);
        for (ServerWorld world : server.getWorlds()) {
            for (ServerPlayerEntity player : world.getPlayers()) {
                ChunkPos center = player.getChunkPos();
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        enqueue(new QueuedChunk(world.getRegistryKey(), new ChunkPos(center.x + dx, center.z + dz)));
                    }
                }
            }
        }

        if (newlyAdded) {
            server.getPlayerManager().broadcast(
                    Text.literal("§c[VoiceBlockRemover] §fБлок §e" + blockId + " §fудаляется в зоне §a256x256+ §fдо самого низа мира!"),
                    false
            );
        }
        return true;
    }

    public static void onChunkLoad(ServerWorld world, WorldChunk chunk) {
        if (BANNED.isEmpty()) return;
        enqueue(new QueuedChunk(world.getRegistryKey(), chunk.getPos()));
    }

    public static void onServerTick(MinecraftServer server) {
        if (QUEUE.isEmpty() || BANNED.isEmpty()) {
            QUEUE.clear();
            QUEUED_SET.clear();
            return;
        }

        int processed = 0;
        while (processed < CHUNKS_PER_TICK && !QUEUE.isEmpty()) {
            QueuedChunk item = QUEUE.poll();
            QUEUED_SET.remove(item);

            ServerWorld world = server.getWorld(item.dimension());
            if (world == null) continue;
            if (!world.getChunkManager().isChunkLoaded(item.chunkPos().x, item.chunkPos().z)) continue;

            WorldChunk chunk = world.getChunk(item.chunkPos().x, item.chunkPos().z);
            clearBannedBlocksInChunk(world, chunk);
            processed++;
        }
    }

    private static void clearBannedBlocksInChunk(ServerWorld world, WorldChunk chunk) {
        int startX = chunk.getPos().getStartX();
        int startZ = chunk.getPos().getStartZ();
        int minY = world.getBottomY();
        int maxY = minY + world.getHeight();
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (int y = minY; y < maxY; y++) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    pos.set(startX + x, y, startZ + z);
                    BlockState state = chunk.getBlockState(pos);
                    if (state.isAir()) continue;

                    Identifier id = Registries.BLOCK.getId(state.getBlock());
                    if (BANNED.contains(id)) {
                        world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    }
                }
            }
        }
    }
}
