package com.openblocks.mixin;

import com.openblocks.feature.devnull.DevNullEventHandler;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts {@link ItemEntity#playerTouch} prior to vanilla inventory insertion
 * so {@link DevNullEventHandler} can fill matching Dev Null filters and void excess items.
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityPickupMixin {
    @Shadow
    private int pickupDelay;

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void openblocks$interceptPlayerTouch(Player player, CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (!self.level().isClientSide()
            && this.pickupDelay == 0
            && !self.isRemoved()
            && DevNullEventHandler.handlePickup(player, self)) {
            ci.cancel();
        }
    }
}
