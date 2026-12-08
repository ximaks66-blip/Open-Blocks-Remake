package com.openblocks.feature.xp.client;

import com.openblocks.feature.xp.AutoEnchantmentSelectPayload;
import com.openblocks.feature.xp.AutoEnchantmentTableMenu;
import com.openblocks.feature.xp.XpMachineMath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class AutoEnchantmentTableScreen extends AbstractContainerScreen<AutoEnchantmentTableMenu> {
    private final Button[] slotButtons = new Button[3];

    public AutoEnchantmentTableScreen(AutoEnchantmentTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < 3; i++) {
            final int slotIndex = i;
            slotButtons[i] = addRenderableWidget(Button.builder(
                    Component.literal("Lv -"),
                    btn -> PacketDistributor.sendToServer(new AutoEnchantmentSelectPayload(menu.getBlockPos(), slotIndex)))
                    .bounds(leftPos + 60, topPos + 15 + i * 19, 76, 17)
                    .build());
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        for (int i = 0; i < 3; i++) {
            int levelCost = menu.getCost(i);
            boolean active = levelCost > 0
                    && menu.getXpFluidAmount() >= XpMachineMath.enchantmentCostMb(levelCost, i);
            slotButtons[i].active = active;
            slotButtons[i].setMessage(levelCost > 0
                    ? Component.literal("Lv " + levelCost + " (" + (i + 1) + ")")
                    : Component.literal("-"));
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        guiGraphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        guiGraphics.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xFF8B8B8B);
        guiGraphics.fill(x + 7, y + 83, x + 169, y + 159, 0xFFC6C6C6);

        guiGraphics.fill(x + 34, y + 23, x + 52, y + 41, 0xFF373737);
        guiGraphics.fill(x + 34, y + 47, x + 52, y + 65, 0xFF373737);
        guiGraphics.fill(x + 144, y + 35, x + 162, y + 53, 0xFF373737);

        guiGraphics.fill(x + 14, y + 18, x + 28, y + 68, 0xFF222222);
        int fillHeight = (50 * menu.getXpFluidAmount()) / menu.getXpFluidCapacity();
        if (fillHeight > 0) {
            guiGraphics.fill(x + 14, y + 68 - fillHeight, x + 28, y + 68, 0xFF70FF30);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
