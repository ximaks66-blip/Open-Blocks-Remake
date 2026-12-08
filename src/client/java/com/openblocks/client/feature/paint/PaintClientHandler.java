package com.openblocks.client.feature.paint;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModMenus;
import com.openblocks.feature.paint.CanvasBlockEntity;
import com.openblocks.feature.paint.PaintBrushData;
import com.openblocks.feature.paint.PaintBrushItem;
import com.openblocks.feature.paint.PaintCanItem;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-only registration for {@link CanvasBakedModel}, paint color providers, and {@link PaintMixerScreen}.
 */
public final class PaintClientHandler {
    private static final ResourceLocation CANVAS_ID = OpenBlocks.id("canvas");
    private static final ResourceLocation CANVAS_MODEL_ID = OpenBlocks.id("block/canvas");

    private PaintClientHandler() {}

    public static void init() {
        ModelLoadingPlugin.register(pluginContext ->
            pluginContext.modifyModelAfterBake().register((original, context) -> {
                if (original == null) {
                    return null;
                }
                ModelResourceLocation topId = context.topLevelId();
                boolean isCanvasBlockState = topId != null
                    && CANVAS_ID.equals(topId.id())
                    && !ModelResourceLocation.INVENTORY_VARIANT.equals(topId.getVariant());
                boolean isCanvasBlockModel = CANVAS_MODEL_ID.equals(context.resourceId());
                if (isCanvasBlockState || isCanvasBlockModel) {
                    return new CanvasBakedModel(original);
                }
                return original;
            })
        );

        ColorProviderRegistry.BLOCK.register((state, world, pos, tintIndex) -> {
            if (world != null && pos != null) {
                Object renderData = world.getBlockEntityRenderData(pos);
                if (renderData instanceof int[] colors && colors.length == 6) {
                    int idx = Math.floorMod(tintIndex, 6);
                    return 0xFF000000 | (colors[idx] & 0xFFFFFF);
                }
                if (world.getBlockEntity(pos) instanceof CanvasBlockEntity canvas) {
                    Direction face = Direction.from3DDataValue(Math.floorMod(tintIndex, 6));
                    return 0xFF000000 | (canvas.getFaceColor(face) & 0xFFFFFF);
                }
            }
            return 0xFFFFFFFF;
        }, ModBlocks.CANVAS);

        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
            if (tintIndex == 1) {
                return 0xFF000000 | (PaintCanItem.getData(stack).color() & 0xFFFFFF);
            }
            return 0xFFFFFFFF;
        }, ModItems.PAINT_CAN);

        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
            if (tintIndex == 1) {
                PaintBrushData data = PaintBrushItem.getData(stack);
                if (data.charges() > 0) {
                    return 0xFF000000 | (data.color() & 0xFFFFFF);
                }
            }
            return 0xFFFFFFFF;
        }, ModItems.PAINT_BRUSH);

        MenuScreens.register(ModMenus.PAINT_MIXER, PaintMixerScreen::new);
    }
}
