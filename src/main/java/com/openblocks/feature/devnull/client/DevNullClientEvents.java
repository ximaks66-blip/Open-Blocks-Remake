package com.openblocks.feature.devnull.client;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Client-only screen registration for {@link DevNullMenu}.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class DevNullClientEvents {
    private DevNullClientEvents() {}

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.DEV_NULL.get(), DevNullScreen::new);
    }
}
