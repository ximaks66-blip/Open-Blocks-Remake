package com.openblocks.feature.paint.client;

import com.openblocks.feature.paint.PaintMixerMenu;
import com.openblocks.feature.paint.PaintMixerMixPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Client-only screen for {@link PaintMixerMenu} with milk tank bar, color preview, and Mix button.
 */
public class PaintMixerScreen extends AbstractContainerScreen<PaintMixerMenu> {
    private static final int MILK_X = 22;
    private static final int MILK_Y = 16;
    private static final int MILK_W = 12;
    private static final int MILK_H = 26;

    public PaintMixerScreen(PaintMixerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(
            Button.builder(
                Component.translatable("button.openblocks.paint_mixer.mix"),
                btn -> PacketDistributor.sendToServer(
                    new PaintMixerMixPayload(this.menu.getBlockPos(), -1)
                )
            ).bounds(this.leftPos + 64, this.topPos + 48, 56, 18).build()
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        guiGraphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFC6C6C6);
        guiGraphics.renderOutline(x, y, this.imageWidth, this.imageHeight, 0xFF373737);

        // Slots
        drawSlot(guiGraphics, x + 133, y + 23); // Paint Can
        drawSlot(guiGraphics, x + 19, y + 47);  // Milk Bucket
        drawSlot(guiGraphics, x + 51, y + 19);  // C
        drawSlot(guiGraphics, x + 71, y + 19);  // M
        drawSlot(guiGraphics, x + 91, y + 19);  // Y
        drawSlot(guiGraphics, x + 111, y + 19); // K

        // Milk bar
        guiGraphics.fill(x + MILK_X, y + MILK_Y, x + MILK_X + MILK_W, y + MILK_Y + MILK_H, 0xFF2B2B2B);
        guiGraphics.renderOutline(x + MILK_X, y + MILK_Y, MILK_W, MILK_H, 0xFF555555);
        int amount = this.menu.getMilkAmount();
        int cap = this.menu.getMilkCapacity();
        if (amount > 0 && cap > 0) {
            int filledH = Math.max(1, (int) Math.round(((double) amount / (double) cap) * (MILK_H - 2)));
            guiGraphics.fill(
                x + MILK_X + 1,
                y + MILK_Y + MILK_H - 1 - filledH,
                x + MILK_X + MILK_W - 1,
                y + MILK_Y + MILK_H - 1,
                0xFFFAFAFA
            );
        }

        // Color preview swatch
        int previewColor = 0xFF000000 | (this.menu.getPreviewColor() & 0xFFFFFF);
        guiGraphics.fill(x + 134, y + 48, x + 150, y + 64, previewColor);
        guiGraphics.renderOutline(x + 134, y + 48, 16, 16, 0xFF373737);

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlot(guiGraphics, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlot(guiGraphics, x + 7 + col * 18, y + 141);
        }
    }

    private static void drawSlot(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
        guiGraphics.fill(x, y, x + 17, y + 1, 0xFF373737);
        guiGraphics.fill(x, y, x + 1, y + 17, 0xFF373737);
        guiGraphics.fill(x + 1, y + 17, x + 18, y + 18, 0xFFFFFFFF);
        guiGraphics.fill(x + 17, y + 1, x + 18, y + 18, 0xFFFFFFFF);
    }
}
