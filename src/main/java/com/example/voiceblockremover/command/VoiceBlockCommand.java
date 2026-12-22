package com.example.voiceblockremover.command;

import com.example.voiceblockremover.world.BlockRemovalManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Set;

public class VoiceBlockCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("vb")
                .requires(source -> source.getServer().isSingleplayer() || source.hasPermissionLevel(2))
                .then(CommandManager.literal("remove")
                        .then(CommandManager.argument("block", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    String raw = StringArgumentType.getString(ctx, "block").trim().toLowerCase();
                                    if (!raw.contains(":")) {
                                        raw = "minecraft:" + raw;
                                    }
                                    Identifier id = Identifier.tryParse(raw);
                                    if (id == null || !BlockRemovalManager.banAndPurgeBlock(ctx.getSource().getServer(), id)) {
                                        ctx.getSource().sendError(Text.literal("§cБлок не найден: " + raw));
                                        return 0;
                                    }
                                    return 1;
                                })))
                .then(CommandManager.literal("list")
                        .executes(ctx -> {
                            Set<Identifier> banned = BlockRemovalManager.getBannedBlocks();
                            if (banned.isEmpty()) {
                                ctx.getSource().sendFeedback(() -> Text.literal("§aСписок удалённых блоков в этом мире пуст."), false);
                            } else {
                                ctx.getSource().sendFeedback(() -> Text.literal("§eУдалённые блоки: §f" + banned), false);
                            }
                            return 1;
                        }))
                .then(CommandManager.literal("clear")
                        .executes(ctx -> {
                            BlockRemovalManager.clearBannedList(ctx.getSource().getServer());
                            ctx.getSource().sendFeedback(() -> Text.literal("§aСписок удалённых блоков очищен."), false);
                            return 1;
                        }))
        );
    }
}
