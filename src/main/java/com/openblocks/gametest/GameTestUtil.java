package com.openblocks.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.network.CommonListenerCookie;
import io.netty.channel.embedded.EmbeddedChannel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import java.util.UUID;

final class GameTestUtil {
    private GameTestUtil() {}

    static int fillFluid(Level level, BlockPos absolutePos, Direction side, FluidStack fluid) {
        ResourceHandler<FluidResource> storage = level.getCapability(Capabilities.Fluid.BLOCK, absolutePos, side);
        if (storage == null || fluid.isEmpty()) {
            return 0;
        }

        try (Transaction transaction = Transaction.openRoot()) {
            int remaining = fluid.getAmount();
            FluidResource resource = FluidResource.of(fluid);
            for (int slot = 0; slot < storage.size() && remaining > 0; slot++) {
                remaining -= storage.insert(slot, resource, remaining, transaction);
            }
            int inserted = fluid.getAmount() - remaining;
            if (inserted > 0) {
                transaction.commit();
            }
            return inserted;
        }
    }

    static ServerPlayer makeMockServerPlayer(GameTestHelper helper) {
        var level = helper.getLevel();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(
            new GameProfile(UUID.randomUUID(), "openblocks-test-player"),
            false
        );
        ServerPlayer player = new ServerPlayer(
            level.getServer(),
            level,
            cookie.gameProfile(),
            cookie.clientInformation()
        ) {
            @Override
            public GameType gameMode() {
                return GameType.CREATIVE;
            }
        };
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        return player;
    }
}
