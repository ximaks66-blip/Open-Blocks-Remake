package com.openblocks.feature.paint.client;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModMenus;
import com.openblocks.feature.paint.CanvasBlockEntity;
import com.openblocks.feature.paint.PaintBrushItem;
import com.openblocks.feature.paint.PaintCanItem;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.color.block.BlockTintSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Client-only baked model wrapping, color handlers, and screen registration for Paint & Canvas.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class PaintClientEvents {
    private PaintClientEvents() {}

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        List<BlockTintSource> faces = IntStream.range(0, 6).mapToObj(tintIndex -> (BlockTintSource) new BlockTintSource() {
            @Override
            public int color(net.minecraft.world.level.block.state.BlockState state) {
                return 0xFFFFFFFF;
            }

            @Override
            public int colorInWorld(
                net.minecraft.world.level.block.state.BlockState state,
                net.minecraft.client.renderer.block.BlockAndTintGetter level,
                net.minecraft.core.BlockPos pos
            ) {
                if (level != null && pos != null && level.getBlockEntity(pos) instanceof CanvasBlockEntity canvas) {
                    return canvas.getFaceColor(net.minecraft.core.Direction.from3DDataValue(tintIndex)) & 0xFFFFFF;
                }
                return 0xFFFFFFFF;
            }
        }).toList();
        event.register(faces, ModBlocks.CANVAS.get());
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.PAINT_MIXER.get(), PaintMixerScreen::new);
    }
}
