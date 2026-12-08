package com.openblocks.client.feature.xp;

import com.openblocks.feature.xp.AutoEnchantmentSelectPayload;
import com.openblocks.feature.xp.AutoEnchantmentTableMenu;
import com.openblocks.feature.xp.XpMachineMath;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Client-only screen for {@link AutoEnchantmentTableMenu} sending {@link AutoEnchantmentSelectPayload}.
 */
public class AutoEnchantmentTableScreen extends AbstractContainerScreen<AutoEnchantmentTableMenu> {
    private final Button[] slotButtons = new Button[3];

    public AutoEnchantmentTableScreen(
        AutoEnchantmentTableMenu menu,
        Inventory playerInventory,
        Component title
    ) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < 3; i++) {
            final int slotIndex = i;
            this.slotButtons[i] = addRenderableWidget(
                Button.builder(
                    Component.literal("Lv -"),
                    btn -> ClientPlayNetworking.send(new AutoEnchantmentSelectPayload(this.menu.getBlockPos(), slotIndex))
                ).bounds(this.leftPos + 60, this.topPos + 15 + i * 19, 76, 17).build()
            );
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        for (int i = 0; i < 3; i++) {
            int levelCost = this.menu.getCost(i);
            boolean active = levelCost > 0
                && this.menu.getXpFluidAmount() >= XpMachineMath.enchantmentCostMb(levelCost, i);
            this.slotButtons[i].active = active;
            this.slotButtons[i].setMessage(
                levelCost > 0
                    ? Component.literal("Lv " + levelCost + " (" + (i + 1) + ")")
                    : Component.literal("-")
            );
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        guiGraphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFC6C6C6);
        guiGraphics.fill(x + 4, y + 4, x + this.imageWidth - 4, y + this.imageHeight - 4, 0xFF8B8B8B);
        guiGraphics.fill(x + 7, y + 83, x + 169, y + 159, 0xFFC6C6C6);

        guiGraphics.fill(x + 34, y + 23, x + 52, y + 41, 0xFF373737);
        guiGraphics.fill(x + 34, y + 47, x + 52, y + 65, 0xFF373737);
        guiGraphics.fill(x + 144, y + 35, x + 162, y + 53, 0xFF373737);

        guiGraphics.fill(x + 14, y + 18, x + 28, y + 68, 0xFF222222);
        int fillHeight = (50 * this.menu.getXpFluidAmount()) / this.menu.getXpFluidCapacity();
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
