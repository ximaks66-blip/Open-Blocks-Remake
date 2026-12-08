package com.openblocks.gametest;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Synchronous payload context for exercising server packet validation in GameTests. */
final class GameTestPayloadContext implements IPayloadContext {
    private final Player player;
    private CustomPacketPayload lastHandledPayload;
    private ConfigurationTask.Type lastFinishedTask;

    GameTestPayloadContext(Player player) {
        this.player = player;
    }

    @Override
    public ICommonPacketListener listener() {
        return null;
    }

    @Override
    public Player player() {
        return this.player;
    }

    @Override
    public CompletableFuture<Void> enqueueWork(Runnable work) {
        work.run();
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public <T> CompletableFuture<T> enqueueWork(Supplier<T> work) {
        return CompletableFuture.completedFuture(work.get());
    }

    @Override
    public PacketFlow flow() {
        return PacketFlow.SERVERBOUND;
    }

    @Override
    public void handle(CustomPacketPayload payload) {
        this.lastHandledPayload = payload;
    }

    @Override
    public void finishCurrentTask(ConfigurationTask.Type type) {
        this.lastFinishedTask = type;
    }

    CustomPacketPayload lastHandledPayload() {
        return this.lastHandledPayload;
    }

    ConfigurationTask.Type lastFinishedTask() {
        return this.lastFinishedTask;
    }
}
