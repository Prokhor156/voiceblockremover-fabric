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
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.UUID;

public class BlockRemovalManager {
    private static final String SAVE_FILE_NAME = "voiceblockremover_banned.txt";
    private static final long MAX_NANOS_PER_TICK = 4_000_000L;
    private static final int MIN_CHUNK_RADIUS = 8;

    private static final Set<Identifier> BANNED_IDS = new HashSet<>();
    private static final Set<Block> BANNED_BLOCKS = new HashSet<>();
    private static final Set<QueuedChunk> QUEUED_SET = new HashSet<>();
    private static final Set<QueuedChunk> CLEANED_CHUNKS = new HashSet<>();
    private static final Map<UUID, ChunkPos> LAST_PLAYER_CHUNK = new HashMap<>();

    private static final PriorityQueue<QueuedChunk> QUEUE =
            new PriorityQueue<>(Comparator.comparingInt(QueuedChunk::distSq));

    private record QueuedChunk(RegistryKey<World> dimension, ChunkPos chunkPos, int distSq) {
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof QueuedChunk other)) return false;
            return dimension.equals(other.dimension) && chunkPos.equals(other.chunkPos);
        }

        @Override
        public int hashCode() {
            return 31 * dimension.hashCode() + chunkPos.hashCode();
        }
    }

    public static void loadWorldData(MinecraftServer server) {
        clearRuntimeCache();

        Path file = getSaveFile(server);
        if (!Files.exists(file)) return;

        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                Identifier id = Identifier.tryParse(trimmed);
                if (id != null && Registries.BLOCK.containsId(id)) {
                    Block block = Registries.BLOCK.get(id);
                    if (block != Blocks.AIR) {
                        BANNED_IDS.add(id);
                        BANNED_BLOCKS.add(block);
                    }
                }
            }
        } catch (IOException e) {
            VoiceBlockRemoverMod.LOGGER.error("Failed to read banned blocks list", e);
        }
    }

    private static void saveWorldData(MinecraftServer server) {
        Path file = getSaveFile(server);
        try {
            List<String> lines = BANNED_IDS.stream().map(Identifier::toString).sorted().toList();
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            VoiceBlockRemoverMod.LOGGER.error("Failed to save banned blocks list", e);
        }
    }

    private static Path getSaveFile(MinecraftServer server) {
        return server.getSavePath(WorldSavePath.ROOT).resolve(SAVE_FILE_NAME);
    }

    public static void clearRuntimeCache() {
        BANNED_IDS.clear();
        BANNED_BLOCKS.clear();
        QUEUE.clear();
        QUEUED_SET.clear();
        CLEANED_CHUNKS.clear();
        LAST_PLAYER_CHUNK.clear();
    }

    public static Set<Identifier> getBannedBlocks() {
        return Collections.unmodifiableSet(BANNED_IDS);
    }

    public static void clearBannedList(MinecraftServer server) {
        clearRuntimeCache();
        saveWorldData(server);
    }

    private static void enqueue(RegistryKey<World> dim, ChunkPos pos, ChunkPos center) {
        int dx = pos.x - center.x;
        int dz = pos.z - center.z;
        QueuedChunk item = new QueuedChunk(dim, pos, dx * dx + dz * dz);
        if (CLEANED_CHUNKS.contains(item)) return;
        if (QUEUED_SET.add(item)) {
            QUEUE.add(item);
        }
    }

    private static void enqueueAroundPlayer(ServerWorld world, ServerPlayerEntity player, int radius) {
        ChunkPos center = player.getChunkPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                enqueue(world.getRegistryKey(), new ChunkPos(center.x + dx, center.z + dz), center);
            }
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

        boolean newlyAdded = BANNED_IDS.add(blockId);
        if (newlyAdded) {
            BANNED_BLOCKS.add(block);
            CLEANED_CHUNKS.clear();
            QUEUE.clear();
            QUEUED_SET.clear();
            saveWorldData(server);
        }

        int radius = Math.max(MIN_CHUNK_RADIUS, Math.min(12, server.getPlayerManager().getViewDistance()));
        for (ServerWorld world : server.getWorlds()) {
            for (ServerPlayerEntity player : world.getPlayers()) {
                enqueueAroundPlayer(world, player, radius);
                LAST_PLAYER_CHUNK.put(player.getUuid(), player.getChunkPos());
            }
        }

        if (newlyAdded) {
            server.getPlayerManager().broadcast(
                    Text.literal("§c[VoiceBlockRemover] §fУдаляю §e" + blockId + " §fвокруг игрока (§a256x256+§f, до самого низа мира)!"),
                    false
            );
        }
        return true;
    }

    public static void onChunkLoad(ServerWorld world, WorldChunk chunk) {
        if (BANNED_BLOCKS.isEmpty()) return;
        ChunkPos pos = chunk.getPos();
        enqueue(world.getRegistryKey(), pos, pos);
    }

    public static void onServerTick(MinecraftServer server) {
        if (BANNED_BLOCKS.isEmpty()) {
            return;
        }

        int radius = Math.max(MIN_CHUNK_RADIUS, Math.min(12, server.getPlayerManager().getViewDistance()));
        for (ServerWorld world : server.getWorlds()) {
            for (ServerPlayerEntity player : world.getPlayers()) {
                ChunkPos current = player.getChunkPos();
                ChunkPos prev = LAST_PLAYER_CHUNK.get(player.getUuid());
                if (prev == null || !prev.equals(current)) {
                    LAST_PLAYER_CHUNK.put(player.getUuid(), current);
                    enqueueAroundPlayer(world, player, radius);
                }
            }
        }

        if (QUEUE.isEmpty()) {
            return;
        }

        long deadline = System.nanoTime() + MAX_NANOS_PER_TICK;

        while (!QUEUE.isEmpty() && System.nanoTime() < deadline) {
            QueuedChunk item = QUEUE.poll();
            QUEUED_SET.remove(item);

            ServerWorld world = server.getWorld(item.dimension());
            if (world == null) continue;
            if (!world.getChunkManager().isChunkLoaded(item.chunkPos().x, item.chunkPos().z)) continue;

            WorldChunk chunk = world.getChunk(item.chunkPos().x, item.chunkPos().z);
            clearBannedBlocksInChunk(world, chunk);
            CLEANED_CHUNKS.add(item);
        }
    }

    private static void clearBannedBlocksInChunk(ServerWorld world, WorldChunk chunk) {
        int startX = chunk.getPos().getStartX();
        int startZ = chunk.getPos().getStartZ();
        int bottomY = world.getBottomY();
        ChunkSection[] sections = chunk.getSectionArray();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        BlockState air = Blocks.AIR.getDefaultState();

        for (int i = 0; i < sections.length; i++) {
            ChunkSection section = sections[i];
            if (section == null || section.isEmpty()) continue;
            if (!section.hasAny(state -> BANNED_BLOCKS.contains(state.getBlock()))) continue;

            int sectionBaseY = bottomY + (i << 4);
            for (int y = 0; y < 16; y++) {
                int worldY = sectionBaseY + y;
                for (int x = 0; x < 16; x++) {
                    int worldX = startX + x;
                    for (int z = 0; z < 16; z++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (BANNED_BLOCKS.contains(state.getBlock())) {
                            pos.set(worldX, worldY, startZ + z);
                            world.setBlockState(pos, air, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
                        }
                    }
                }
            }
        }
    }
}
