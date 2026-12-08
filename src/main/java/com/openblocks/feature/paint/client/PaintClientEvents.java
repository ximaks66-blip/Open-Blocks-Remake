package com.openblocks.feature.paint.client;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModMenus;
import com.openblocks.feature.paint.CanvasBlockEntity;
import com.openblocks.feature.paint.PaintBrushItem;
import com.openblocks.feature.paint.PaintCanItem;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Client-only baked model wrapping, color handlers, and screen registration for Paint & Canvas.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class PaintClientEvents {
    private PaintClientEvents() {}

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        ModelResourceLocation canvasLoc = BlockModelShaper.stateToModelLocation(ModBlocks.CANVAS.get().defaultBlockState());
        BakedModel original = event.getModels().get(canvasLoc);
        if (original != null) {
            event.getModels().put(canvasLoc, new CanvasBakedModel(original));
        }
    }

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> {
            if (level == null || pos == null || tintIndex < 0 || tintIndex >= 6) {
                return 0xFFFFFFFF;
            }
            ModelData modelData = level.getModelData(pos);
            int[] colors = modelData.get(CanvasBlockEntity.FACE_COLORS);
            if (colors != null && tintIndex < colors.length) {
                return colors[tintIndex] & 0xFFFFFF;
            }
            if (level.getBlockEntity(pos) instanceof CanvasBlockEntity canvas) {
                return canvas.getFaceColor(Direction.from3DDataValue(tintIndex)) & 0xFFFFFF;
            }
            return 0xFFFFFFFF;
        }, ModBlocks.CANVAS.get());
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex == 1) {
                var data = PaintBrushItem.getData(stack);
                return data.charges() > 0 ? (0xFF000000 | (data.color() & 0xFFFFFF)) : 0xFFFFFFFF;
            }
            return -1;
        }, ModItems.PAINT_BRUSH.get());

        event.register((stack, tintIndex) -> {
            if (tintIndex == 1) {
                var data = PaintCanItem.getData(stack);
                return data.amount() > 0 ? (0xFF000000 | (data.color() & 0xFFFFFF)) : 0xFFFFFFFF;
            }
            return -1;
        }, ModItems.PAINT_CAN.get());
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.PAINT_MIXER.get(), PaintMixerScreen::new);
    }
}
