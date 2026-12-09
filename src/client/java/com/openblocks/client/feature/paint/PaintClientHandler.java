package com.openblocks.client.feature.paint;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModMenus;
import com.openblocks.feature.paint.CanvasBlockEntity;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.gui.screens.MenuScreens;

/**
 * Client-only registration for Canvas tint sources and {@link PaintMixerScreen}.
 */
public final class PaintClientHandler {
    private PaintClientHandler() {}

    public static void init() {
        BlockColorRegistry.register((state, world, pos, colorsOut) -> {
            if (world != null && pos != null) {
                Object renderData = world.getBlockEntityRenderData(pos);
                if (renderData instanceof int[] faceColors && faceColors.length == 6) {
                    for (int color : faceColors) {
                        colorsOut.add(0xFF000000 | (color & 0xFFFFFF));
                    }
                    return;
                }
                if (world.getBlockEntity(pos) instanceof CanvasBlockEntity canvas) {
                    for (int color : canvas.getFaceColorsCopy()) {
                        colorsOut.add(0xFF000000 | (color & 0xFFFFFF));
                    }
                    return;
                }
            }
            for (int i = 0; i < 6; i++) colorsOut.add(0xFFFFFFFF);
        }, ModBlocks.CANVAS);

        MenuScreens.register(ModMenus.PAINT_MIXER, PaintMixerScreen::new);
    }
}
