package com.openblocks.feature.grave;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

/**
 * Writes and restores compressed NBT inventory snapshots under {@code world/data/openblocks_backups/}.
 */
public final class InventoryBackupManager {
    private static final DateTimeFormatter TS_FORMAT =
        DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS").withZone(ZoneOffset.UTC);
    private static final AtomicInteger SEQUENCE = new AtomicInteger(0);

    private static final String TAG_PLAYER_NAME = "PlayerName";
    private static final String TAG_PLAYER_UUID = "PlayerUuid";
    private static final String TAG_TIMESTAMP = "Timestamp";
    private static final String TAG_ITEMS = "Items";

    private InventoryBackupManager() {}

    public static Path getBackupDirectory(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("data").resolve("openblocks_backups");
    }

    public static Optional<Path> saveBackup(ServerPlayer player, List<ItemStack> items) {
        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return Optional.empty();
        }

        List<ItemStack> snapshot = new ArrayList<>();
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                snapshot.add(stack.copy());
            }
        }
        // Also capture any live inventory slots if not yet drained (e.g. keepInventory or pre-drop snapshots)
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack invStack = player.getInventory().getItem(i);
            if (!invStack.isEmpty()) {
                snapshot.add(invStack.copy());
            }
        }
        for (IGraveExtraInventoryProvider provider : IGraveExtraInventoryProvider.Registry.getProviders()) {
            provider.captureForBackup(player, snapshot);
        }

        if (snapshot.isEmpty()) {
            return Optional.empty();
        }

        try {
            Path dir = getBackupDirectory(server);
            Files.createDirectories(dir);

            String ts = TS_FORMAT.format(Instant.now());
            int seq = SEQUENCE.getAndIncrement() % 1000;
            String fileName = player.getUUID() + "_" + ts + "_" + seq + ".nbt";
            Path target = dir.resolve(fileName);

            CompoundTag root = new CompoundTag();
            root.putString(TAG_PLAYER_NAME, player.getPlainTextName());
            root.putString(TAG_PLAYER_UUID, player.getUUID().toString());
            root.putLong(TAG_TIMESTAMP, System.currentTimeMillis());

            var registries = player.registryAccess();
            root.store(
                TAG_ITEMS,
                ItemStack.CODEC.listOf(),
                registries.createSerializationContext(NbtOps.INSTANCE),
                snapshot
            );

            NbtIo.writeCompressed(root, target);
            pruneOldBackups(dir, player.getUUID(), Config.GRAVE_MAX_BACKUPS_PER_PLAYER.get());
            return Optional.of(target);
        } catch (IOException e) {
            OpenBlocks.LOGGER.error("Failed to write inventory backup for {}", player.getPlainTextName(), e);
            return Optional.empty();
        }
    }

    public static List<Path> listBackups(MinecraftServer server, UUID playerUuid) {
        Path dir = getBackupDirectory(server);
        if (!Files.isDirectory(dir)) {
            return List.of();
        }
        String prefix = playerUuid + "_";
        try (Stream<Path> stream = Files.list(dir)) {
            return stream
                .filter(Files::isRegularFile)
                .filter(p -> {
                    String name = p.getFileName().toString();
                    return name.startsWith(prefix) && name.endsWith(".nbt");
                })
                .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                .toList();
        } catch (IOException e) {
            OpenBlocks.LOGGER.error("Failed to list backups for {}", playerUuid, e);
            return List.of();
        }
    }

    public static int restoreBackup(ServerPlayer target, @Nullable String backupFileName) {
        MinecraftServer server = target.level().getServer();
        if (server == null) {
            return -1;
        }
        List<Path> backups = listBackups(server, target.getUUID());
        if (backups.isEmpty()) {
            return 0;
        }

        Path selected;
        if (backupFileName == null || backupFileName.isBlank()) {
            selected = backups.getFirst();
        } else {
            selected = backups.stream()
                .filter(p -> p.getFileName().toString().equals(backupFileName))
                .findFirst()
                .orElse(null);
            if (selected == null) {
                return -1;
            }
        }

        try {
            CompoundTag root = NbtIo.readCompressed(selected, NbtAccounter.unlimitedHeap());
            var registries = target.registryAccess();
            int restored = 0;
            List<ItemStack> list = root.read(
                TAG_ITEMS,
                ItemStack.CODEC.listOf(),
                registries.createSerializationContext(NbtOps.INSTANCE)
            ).orElse(List.of());
            for (ItemStack stack : list) {
                if (!stack.isEmpty()) {
                    if (!target.getInventory().add(stack)) {
                        target.drop(stack, false, Prediction.SERVER_ONLY);
                    }
                    restored++;
                }
            }
            return restored;
        } catch (IOException e) {
            OpenBlocks.LOGGER.error("Failed to restore inventory backup {}", selected, e);
            return -1;
        }
    }

    private static void pruneOldBackups(Path dir, UUID playerUuid, int maxKeep) throws IOException {
        String prefix = playerUuid + "_";
        List<Path> existing;
        try (Stream<Path> stream = Files.list(dir)) {
            existing = stream
                .filter(Files::isRegularFile)
                .filter(p -> {
                    String name = p.getFileName().toString();
                    return name.startsWith(prefix) && name.endsWith(".nbt");
                })
                .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                .toList();
        }
        for (int i = maxKeep; i < existing.size(); i++) {
            Files.deleteIfExists(existing.get(i));
        }
    }
}
