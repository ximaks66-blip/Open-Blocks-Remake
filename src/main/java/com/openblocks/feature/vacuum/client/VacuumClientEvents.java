package com.openblocks.feature.vacuum.client;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Client-only menu screen registration for Vacuum Hopper.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class VacuumClientEvents {
    private VacuumClientEvents() {}

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.VACUUM_HOPPER.get(), VacuumHopperScreen::new);
    }
}
