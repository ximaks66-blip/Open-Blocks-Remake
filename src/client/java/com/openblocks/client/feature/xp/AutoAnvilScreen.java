package com.openblocks.client.feature.xp;

import com.openblocks.feature.xp.AutoAnvilMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Client-only screen for {@link AutoAnvilMenu}.
 */
public class AutoAnvilScreen extends AbstractContainerScreen<AutoAnvilMenu> {
    public AutoAnvilScreen(AutoAnvilMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        guiGraphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFC6C6C6);
        guiGraphics.fill(x + 4, y + 4, x + this.imageWidth - 4, y + this.imageHeight - 4, 0xFF8B8B8B);
        guiGraphics.fill(x + 7, y + 83, x + 169, y + 159, 0xFFC6C6C6);

        guiGraphics.fill(x + 43, y + 34, x + 61, y + 52, 0xFF373737);
        guiGraphics.fill(x + 75, y + 34, x + 93, y + 52, 0xFF373737);
        guiGraphics.fill(x + 133, y + 34, x + 151, y + 52, 0xFF373737);

        guiGraphics.fill(x + 15, y + 18, x + 29, y + 68, 0xFF222222);
        int fillHeight = (50 * this.menu.getXpFluidAmount()) / this.menu.getXpFluidCapacity();
        if (fillHeight > 0) {
            guiGraphics.fill(x + 15, y + 68 - fillHeight, x + 29, y + 68, 0xFF70FF30);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        int cost = this.menu.getRequiredMb();
        if (cost > 0) {
            guiGraphics.drawString(this.font, cost + " mB", 96, 22, 0xFFE0FF80, false);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
