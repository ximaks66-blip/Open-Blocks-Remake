package com.openblocks.client.feature.trophy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.openblocks.OpenBlocks;
import com.openblocks.feature.trophy.TrophyBlock;
import com.openblocks.feature.trophy.TrophyBlockEntity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Renders miniature cached entities on top of {@link TrophyBlockEntity} pedestals, isolated with try/catch.
 */
public class TrophyBlockEntityRenderer implements BlockEntityRenderer<TrophyBlockEntity> {
    private static final Map<ResourceLocation, Entity> ENTITY_CACHE = new HashMap<>();

    private final EntityRenderDispatcher entityRenderDispatcher;

    public TrophyBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.entityRenderDispatcher = context.getEntityRenderer();
    }

    public static void clearCache() {
        ENTITY_CACHE.clear();
    }

    @Override
    public void render(
        TrophyBlockEntity blockEntity,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    ) {
        Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }

        ResourceLocation entityId = blockEntity.getEntityTypeId();
        Entity cachedEntity = getOrCreateEntity(entityId, level);
        if (cachedEntity == null) {
            return;
        }

        Direction facing = blockEntity.getBlockState().hasProperty(TrophyBlock.FACING)
            ? blockEntity.getBlockState().getValue(TrophyBlock.FACING)
            : Direction.NORTH;
        float yaw = switch (facing) {
            case SOUTH -> 0.0F;
            case WEST -> 90.0F;
            case NORTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 180.0F;
        };

        float scale = getEntityScale(entityId);
        poseStack.pushPose();
        poseStack.translate(0.5, 0.25, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.scale(scale, scale, scale);

        try {
            this.entityRenderDispatcher.setRenderShadow(false);
            this.entityRenderDispatcher.render(cachedEntity, 0.0, 0.0, 0.0, 0.0F, 0.0F, poseStack, bufferSource, packedLight);
        } catch (Throwable throwable) {
            OpenBlocks.LOGGER.debug("Failed to render trophy entity {}: {}", entityId, throwable.getMessage());
        } finally {
            this.entityRenderDispatcher.setRenderShadow(true);
            poseStack.popPose();
        }
    }

    @Nullable
    private static Entity getOrCreateEntity(ResourceLocation entityId, Level level) {
        if (ENTITY_CACHE.containsKey(entityId)) {
            Entity existing = ENTITY_CACHE.get(entityId);
            if (existing != null && existing.level() == level) {
                return existing;
            }
            if (existing == null) {
                return null;
            }
        }

        Entity created = null;
        try {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).orElse(null);
            if (type != null) {
                created = type.create(level);
            }
        } catch (Throwable throwable) {
            OpenBlocks.LOGGER.warn("Failed to instantiate trophy entity {}: {}", entityId, throwable.getMessage());
        }
        ENTITY_CACHE.put(entityId, created);
        return created;
    }

    private static float getEntityScale(ResourceLocation entityId) {
        return switch (entityId.getPath()) {
            case "ghast" -> 0.12F;
            case "elder_guardian" -> 0.2F;
            case "enderman", "iron_golem", "wither_skeleton" -> 0.3F;
            case "slime", "magma_cube" -> 0.55F;
            default -> 0.4F;
        };
    }
}
