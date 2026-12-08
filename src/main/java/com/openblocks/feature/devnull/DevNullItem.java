package com.openblocks.feature.devnull;

import com.openblocks.Config;
import com.openblocks.core.registry.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/**
 * {@code /dev/null} item: stores one filtered stack, voids excess pickups, and can place stored blocks directly.
 */
public class DevNullItem extends Item {
    public DevNullItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!Config.isFeatureEnabled("dev_null")) {
            return InteractionResultHolder.pass(stack);
        }
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                openGui(serverPlayer, hand);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (!Config.isFeatureEnabled("dev_null")) {
            return InteractionResult.PASS;
        }
        if (player != null && player.isShiftKeyDown()) {
            if (!context.getLevel().isClientSide && player instanceof ServerPlayer serverPlayer) {
                openGui(serverPlayer, context.getHand());
            }
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }

        ItemStack devNullStack = context.getItemInHand();
        DevNullData data = devNullStack.get(ModDataComponents.DEV_NULL_DATA.get());
        if (data == null) {
            return InteractionResult.PASS;
        }
        ItemStack stored = data.getStoredStack();
        if (stored.isEmpty() || !(stored.getItem() instanceof BlockItem blockItem)) {
            return InteractionResult.PASS;
        }

        ItemStack placementStack = stored.copy();
        BlockPlaceContext placeContext = new BlockPlaceContext(
            context.getLevel(),
            player,
            context.getHand(),
            placementStack,
            new BlockHitResult(
                context.getClickLocation(),
                context.getClickedFace(),
                context.getClickedPos(),
                context.isInside()
            )
        );
        InteractionResult placeResult = blockItem.place(placeContext);
        if (placeResult.consumesAction()
            && !context.getLevel().isClientSide
            && (player == null || !player.getAbilities().instabuild)) {
            devNullStack.set(ModDataComponents.DEV_NULL_DATA.get(), DevNullData.of(placementStack));
        }
        return placeResult;
    }

    private static void openGui(ServerPlayer player, InteractionHand hand) {
        int slotIndex = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : 40;
        player.openMenu(
            new SimpleMenuProvider(
                (id, inv, p) -> new DevNullMenu(id, inv, slotIndex),
                Component.translatable("item.openblocks.dev_null")
            ),
            buf -> buf.writeVarInt(slotIndex)
        );
    }
}
