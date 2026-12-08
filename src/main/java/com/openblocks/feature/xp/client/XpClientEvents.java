package com.openblocks.feature.xp.client;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class XpClientEvents {
    private XpClientEvents() {}

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.XP_BOTTLER.get(), XpBottlerScreen::new);
        event.register(ModMenus.AUTO_ANVIL.get(), AutoAnvilScreen::new);
        event.register(ModMenus.AUTO_ENCHANTMENT_TABLE.get(), AutoEnchantmentTableScreen::new);
    }
}
