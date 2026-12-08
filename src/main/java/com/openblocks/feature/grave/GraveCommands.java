package com.openblocks.feature.grave;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.openblocks.OpenBlocks;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Admin commands {@code /ob_inventory list <player>} and {@code /ob_inventory restore <player> [backup_name]}.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID)
public final class GraveCommands {
    private GraveCommands() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("ob_inventory")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(
                    Commands.literal("list")
                        .then(
                            Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> listBackups(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                        )
                )
                .then(
                    Commands.literal("restore")
                        .then(
                            Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> restoreBackup(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    null
                                ))
                                .then(
                                    Commands.argument("backup_name", StringArgumentType.string())
                                        .executes(ctx -> restoreBackup(
                                            ctx.getSource(),
                                            EntityArgument.getPlayer(ctx, "player"),
                                            StringArgumentType.getString(ctx, "backup_name")
                                        ))
                                )
                        )
                )
        );
    }

    private static int listBackups(CommandSourceStack source, ServerPlayer target) {
        List<Path> backups = InventoryBackupManager.listBackups(source.getServer(), target.getUUID());
        if (backups.isEmpty()) {
            source.sendSuccess(
                () -> Component.translatable("command.openblocks.inventory.list.empty", target.getDisplayName()),
                false
            );
            return 0;
        }
        source.sendSuccess(
            () -> Component.translatable(
                "command.openblocks.inventory.list.header",
                target.getDisplayName(),
                backups.size()
            ),
            false
        );
        for (Path path : backups) {
            source.sendSuccess(() -> Component.literal(" - " + path.getFileName()), false);
        }
        return backups.size();
    }

    private static int restoreBackup(CommandSourceStack source, ServerPlayer target, @Nullable String backupName) {
        int restored = InventoryBackupManager.restoreBackup(target, backupName);
        if (restored <= 0) {
            source.sendFailure(
                Component.translatable("command.openblocks.inventory.restore.failed", target.getDisplayName())
            );
            return 0;
        }
        source.sendSuccess(
            () -> Component.translatable(
                "command.openblocks.inventory.restore.success",
                restored,
                target.getDisplayName()
            ),
            true
        );
        return restored;
    }
}
