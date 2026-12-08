package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import java.util.function.Supplier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, OpenBlocks.MOD_ID);

    public static final Supplier<AttachmentType<Boolean>> GLIDER_DEPLOYED =
        ATTACHMENT_TYPES.register("glider_deployed", () -> AttachmentType.builder(() -> Boolean.FALSE).build());

    public static final Supplier<AttachmentType<Boolean>> SLEEPING_IN_BAG =
        ATTACHMENT_TYPES.register("sleeping_in_bag", () -> AttachmentType.builder(() -> Boolean.FALSE).build());

    private ModAttachments() {}

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
