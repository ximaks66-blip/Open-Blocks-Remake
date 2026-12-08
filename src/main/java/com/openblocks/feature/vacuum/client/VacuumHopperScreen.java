package com.openblocks.feature.vacuum.client;

import com.openblocks.feature.vacuum.VacuumHopperMenu;
import com.openblocks.feature.vacuum.VacuumHopperSidePayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.client.input.MouseButtonEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Client-only screen for {@link VacuumHopperMenu} displaying slots, Liquid XP bar, and sided output toggles.
 */
public class VacuumHopperScreen extends AbstractContainerScreen<VacuumHopperMenu> {
    private static final Direction[] BUTTON_ORDER = {
        Direction.DOWN, Direction.UP, Direction.NORTH,
        Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    private static final int GAUGE_X = 14;
    private static final int GAUGE_Y = 20;
    private static final int GAUGE_W = 14;
    private static final int GAUGE_H = 52;

    private static final int GRID_X = 138;
    private static final int ITEM_GRID_Y = 20;
    private static final int FLUID_GRID_Y = 52;
    private static final int BTN_SIZE = 10;
    private static final int BTN_STEP = 11;

    public VacuumHopperScreen(VacuumHopperMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 176);
        this.inventoryLabelY = 82;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

        if (isHovering(GAUGE_X, GAUGE_Y, GAUGE_W, GAUGE_H, mouseX, mouseY)) {
            guiGraphics.setTooltipForNextFrame(
                this.font,
                Component.translatable("tooltip.openblocks.vacuum_hopper.xp", this.menu.getXpAmount(), this.menu.getXpCapacity()),
                mouseX,
                mouseY
            );
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        // Main panel
        guiGraphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFC6C6C6);
        guiGraphics.outline(x, y, this.imageWidth, this.imageHeight, 0xFF373737);

        // 10 hopper slots
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 5; col++) {
                drawSlot(guiGraphics, x + 43 + col * 18, y + 19 + row * 18);
            }
        }

        // Player inventory slots
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlot(guiGraphics, x + 7 + col * 18, y + 93 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlot(guiGraphics, x + 7 + col * 18, y + 151);
        }

        // Liquid XP vertical bar
        guiGraphics.fill(x + GAUGE_X, y + GAUGE_Y, x + GAUGE_X + GAUGE_W, y + GAUGE_Y + GAUGE_H, 0xFF2B2B2B);
        guiGraphics.outline(x + GAUGE_X, y + GAUGE_Y, GAUGE_W, GAUGE_H, 0xFF555555);
        int amount = this.menu.getXpAmount();
        int cap = this.menu.getXpCapacity();
        if (amount > 0 && cap > 0) {
            int filledH = Math.max(1, (int) Math.round(((double) amount / (double) cap) * (GAUGE_H - 2)));
            guiGraphics.fill(
                x + GAUGE_X + 1,
                y + GAUGE_Y + GAUGE_H - 1 - filledH,
                x + GAUGE_X + GAUGE_W - 1,
                y + GAUGE_Y + GAUGE_H - 1,
                0xFF66FF33
            );
        }

        // Side output toggle buttons
        drawSideGrid(guiGraphics, x + GRID_X, y + ITEM_GRID_Y, false);
        drawSideGrid(guiGraphics, x + GRID_X, y + FLUID_GRID_Y, true);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.extractLabels(guiGraphics, mouseX, mouseY);
        guiGraphics.text(this.font, "I", GRID_X - 8, ITEM_GRID_Y + 6, 0x404040, false);
        guiGraphics.text(this.font, "X", GRID_X - 8, FLUID_GRID_Y + 6, 0x404040, false);
    }

    private void drawSideGrid(GuiGraphicsExtractor guiGraphics, int startX, int startY, boolean isFluid) {
        for (int i = 0; i < BUTTON_ORDER.length; i++) {
            Direction dir = BUTTON_ORDER[i];
            int col = i % 3;
            int row = i / 3;
            int bx = startX + col * BTN_STEP;
            int by = startY + row * BTN_STEP;
            boolean active = isFluid ? this.menu.isFluidOutputEnabled(dir) : this.menu.isItemOutputEnabled(dir);
            int bg = active ? (isFluid ? 0xFF3CB371 : 0xFF4A90E2) : 0xFF8B8B8B;
            guiGraphics.fill(bx, by, bx + BTN_SIZE, by + BTN_SIZE, bg);
            guiGraphics.outline(bx, by, BTN_SIZE, BTN_SIZE, 0xFF202020);
            String label = dir.getName().substring(0, 1).toUpperCase();
            guiGraphics.text(this.font, label, bx + 2, by + 1, 0xFFFFFF, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button == 0) {
            if (handleGridClick(mouseX, mouseY, ITEM_GRID_Y, false)
                || handleGridClick(mouseX, mouseY, FLUID_GRID_Y, true)) {
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean handleGridClick(double mouseX, double mouseY, int gridRelY, boolean isFluid) {
        for (int i = 0; i < BUTTON_ORDER.length; i++) {
            int col = i % 3;
            int row = i / 3;
            int relX = GRID_X + col * BTN_STEP;
            int relY = gridRelY + row * BTN_STEP;
            if (isHovering(relX, relY, BTN_SIZE, BTN_SIZE, mouseX, mouseY)) {
                ClientPacketDistributor.sendToServer(
                    new VacuumHopperSidePayload(this.menu.getBlockPos(), BUTTON_ORDER[i], isFluid)
                );
                return true;
            }
        }
        return false;
    }

    private static void drawSlot(GuiGraphicsExtractor guiGraphics, int x, int y) {
        guiGraphics.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
        guiGraphics.fill(x, y, x + 17, y + 1, 0xFF373737);
        guiGraphics.fill(x, y, x + 1, y + 17, 0xFF373737);
        guiGraphics.fill(x + 1, y + 17, x + 18, y + 18, 0xFFFFFFFF);
        guiGraphics.fill(x + 17, y + 1, x + 18, y + 18, 0xFFFFFFFF);
    }
}
