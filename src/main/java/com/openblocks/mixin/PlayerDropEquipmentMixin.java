package com.openblocks.mixin;

import com.openblocks.feature.grave.GraveEventHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts player equipment drops on death before vanilla scatters items,
 * allowing {@link GraveEventHandler} to store them safely in a Grave and backup file.
 */
@Mixin(Player.class)
public abstract class PlayerDropEquipmentMixin {
    @Inject(method = "dropEquipment", at = @At("HEAD"), cancellable = true)
    private void openblocks$interceptDropEquipment(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer serverPlayer
            && GraveEventHandler.handlePlayerDropEquipment(serverPlayer)) {
            ci.cancel();
        }
    }
}
