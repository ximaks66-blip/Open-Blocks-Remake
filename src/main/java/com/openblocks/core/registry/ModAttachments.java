package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

/**
 * Central Fabric {@link AttachmentType} registry for OpenBlocks Modern (Fabric 1.21.1).
 */
@SuppressWarnings("UnstableApiUsage")
public final class ModAttachments {
    public static final AttachmentType<Boolean> GLIDER_DEPLOYED = AttachmentRegistry.create(
        OpenBlocks.id("glider_deployed"),
        builder -> builder.initializer(() -> Boolean.FALSE)
    );

    public static final AttachmentType<Boolean> SLEEPING_IN_BAG = AttachmentRegistry.create(
        OpenBlocks.id("sleeping_in_bag"),
        builder -> builder.initializer(() -> Boolean.FALSE)
    );

    private ModAttachments() {}

    public static void init() {}
}
