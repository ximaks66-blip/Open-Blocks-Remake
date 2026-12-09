package com.openblocks.feature.devnull;

import java.util.function.Consumer;

import net.minecraft.world.item.component.TooltipDisplay;

import com.openblocks.core.util.OpenBlocksInteractionResults;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModDataComponents;
import java.util.List;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Filter-void item that absorbs excess picked-up matching items and can place filtered blocks directly.
 */
public class DevNullItem extends Item {
    public DevNullItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        DevNullData data = stack.get(ModDataComponents.DEV_NULL_DATA);
        if (data != null) {
            ItemStack stored = data.getStoredStack();
            if (!stored.isEmpty()) {
                tooltipAdder.accept(
                    Component.translatable("tooltip.openblocks.dev_null.stored", stored.getHoverName(), stored.getCount())
                        .withStyle(ChatFormatting.GRAY)
                );
                return;
            }
        }
        tooltipAdder.accept(Component.translatable("tooltip.openblocks.dev_null.empty").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!OpenBlocksConfig.isFeatureEnabled("dev_null")) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                openGui(serverPlayer, hand);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (!OpenBlocksConfig.isFeatureEnabled("dev_null")) {
            return InteractionResult.PASS;
        }
        if (player != null && player.isShiftKeyDown()) {
            if (!context.getLevel().isClientSide() && player instanceof ServerPlayer serverPlayer) {
                openGui(serverPlayer, context.getHand());
            }
            return OpenBlocksInteractionResults.sidedSuccess(context.getLevel().isClientSide());
        }

        ItemStack devNullStack = context.getItemInHand();
        DevNullData data = devNullStack.get(ModDataComponents.DEV_NULL_DATA);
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
            && !context.getLevel().isClientSide()
            && (player == null || !player.getAbilities().instabuild)) {
            devNullStack.set(ModDataComponents.DEV_NULL_DATA, DevNullData.of(placementStack));
        }
        return placeResult;
    }

    private static void openGui(ServerPlayer player, InteractionHand hand) {
        int slotIndex = hand == InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : 40;
        player.openMenu(new ExtendedMenuProvider<Integer>() {
            @Override
            public Integer getScreenOpeningData(ServerPlayer sp) {
                return slotIndex;
            }

            @Override
            public Component getDisplayName() {
                return Component.translatable("item.openblocks.dev_null");
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player p) {
                return new DevNullMenu(containerId, playerInventory, slotIndex);
            }
        });
    }
}
