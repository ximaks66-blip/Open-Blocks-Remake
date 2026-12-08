package com.openblocks.feature.xp.client;

import com.openblocks.feature.xp.AutoAnvilMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class AutoAnvilScreen extends AbstractContainerScreen<AutoAnvilMenu> {
    public AutoAnvilScreen(AutoAnvilMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);


    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        int x = leftPos;
        int y = topPos;
        guiGraphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        guiGraphics.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xFF8B8B8B);
        guiGraphics.fill(x + 7, y + 83, x + 169, y + 159, 0xFFC6C6C6);

        guiGraphics.fill(x + 43, y + 34, x + 61, y + 52, 0xFF373737);
        guiGraphics.fill(x + 75, y + 34, x + 93, y + 52, 0xFF373737);
        guiGraphics.fill(x + 133, y + 34, x + 151, y + 52, 0xFF373737);

        guiGraphics.fill(x + 15, y + 18, x + 29, y + 68, 0xFF222222);
        int fillHeight = (50 * menu.getXpFluidAmount()) / menu.getXpFluidCapacity();
        if (fillHeight > 0) {
            guiGraphics.fill(x + 15, y + 68 - fillHeight, x + 29, y + 68, 0xFF70FF30);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.extractLabels(guiGraphics, mouseX, mouseY);
        int cost = menu.getRequiredMb();
        if (cost > 0) {
            guiGraphics.text(font, cost + " mB", 96, 22, 0xFFE0FF80, false);
        }
    }
}
