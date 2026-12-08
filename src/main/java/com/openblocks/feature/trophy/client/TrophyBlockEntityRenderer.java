package com.openblocks.feature.trophy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.openblocks.OpenBlocks;
import com.openblocks.feature.trophy.TrophyBlock;
import com.openblocks.feature.trophy.TrophyBlockEntity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Trophy entity rendering adapted to the extraction and submit renderer. */
public final class TrophyBlockEntityRenderer implements BlockEntityRenderer<TrophyBlockEntity, TrophyBlockEntityRenderer.State> {
    private static final Map<Identifier, Entity> ENTITY_CACHE = new HashMap<>();
    private final EntityRenderDispatcher entityRenderer;

    public static final class State extends BlockEntityRenderState {
        private EntityRenderState entity;
        private float yaw;
        private float scale;
    }

    public TrophyBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.entityRenderer = context.entityRenderer();
    }

    public static void clearCache() { ENTITY_CACHE.clear(); }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(TrophyBlockEntity blockEntity, State state, float partialTick, Vec3 cameraPos,
            net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        state.entity = null;
        Level level = blockEntity.getLevel();
        if (level == null) return;
        Identifier entityId = blockEntity.getEntityTypeId();
        Entity entity = getOrCreateEntity(entityId, level);
        if (entity == null) return;
        state.entity = this.entityRenderer.extractEntity(entity, partialTick);
        state.entity.shadowRadius = 0.0F;
        Direction facing = blockEntity.getBlockState().hasProperty(TrophyBlock.FACING)
            ? blockEntity.getBlockState().getValue(TrophyBlock.FACING) : Direction.NORTH;
        state.yaw = switch (facing) {
            case SOUTH -> 0.0F;
            case WEST -> 90.0F;
            case NORTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 180.0F;
        };
        state.scale = getEntityScale(entityId);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (state.entity == null) return;
        poseStack.pushPose();
        poseStack.translate(0.5, 0.25, 0.5);
        poseStack.rotateDegrees(Axis.YP, state.yaw);
        poseStack.scale(state.scale, state.scale, state.scale);
        try {
            this.entityRenderer.submit(state.entity, cameraState, 0.0, 0.0, 0.0, poseStack, collector);
        } catch (Throwable throwable) {
            OpenBlocks.LOGGER.debug("Failed to submit trophy entity {}: {}", state.entity.entityType, throwable.getMessage());
        } finally {
            poseStack.popPose();
        }
    }

    @Nullable
    private static Entity getOrCreateEntity(Identifier entityId, Level level) {
        Entity existing = ENTITY_CACHE.get(entityId);
        if (existing != null && existing.level() == level) return existing;
        Entity created = null;
        try {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).orElse(null);
            if (type != null) created = type.create(level, EntitySpawnReason.COMMAND);
        } catch (Throwable throwable) {
            OpenBlocks.LOGGER.warn("Failed to instantiate trophy entity {}: {}", entityId, throwable.getMessage());
        }
        ENTITY_CACHE.put(entityId, created);
        return created;
    }

    private static float getEntityScale(Identifier entityId) {
        return switch (entityId.getPath()) {
            case "ghast" -> 0.12F;
            case "elder_guardian" -> 0.2F;
            case "enderman", "iron_golem", "wither_skeleton" -> 0.3F;
            case "slime", "magma_cube" -> 0.55F;
            default -> 0.4F;
        };
    }
}
