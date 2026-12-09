package com.openblocks.client.feature.trophy;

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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Extracts a miniature entity state and submits it with the regular entity renderer. */
public final class TrophyBlockEntityRenderer implements BlockEntityRenderer<TrophyBlockEntity, TrophyBlockEntityRenderer.State> {
    private static final Map<Identifier, Entity> ENTITY_CACHE = new HashMap<>();

    public static final class State extends BlockEntityRenderState {
        private EntityRenderState entityState;
        private float yaw;
        private float scale;
    }

    private final EntityRenderDispatcher dispatcher;

    public TrophyBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.dispatcher = context.entityRenderer();
    }

    public static void clearCache() {
        ENTITY_CACHE.clear();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TrophyBlockEntity blockEntity, State state, float partialTick, Vec3 cameraPos,
                                  net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderState.extractBase(blockEntity, state, overlay);
        Level level = blockEntity.getLevel();
        if (level == null) {
            state.entityState = null;
            return;
        }
        Identifier id = blockEntity.getEntityTypeId();
        Entity entity = getOrCreateEntity(id, level);
        if (entity == null) {
            state.entityState = null;
            return;
        }
        try {
            state.entityState = this.dispatcher.extractEntity(entity, partialTick);
            state.entityState.shadowRadius = 0;
            Direction facing = blockEntity.getBlockState().hasProperty(TrophyBlock.FACING)
                ? blockEntity.getBlockState().getValue(TrophyBlock.FACING) : Direction.NORTH;
            state.yaw = switch (facing) {
                case SOUTH -> 0.0F;
                case WEST -> 90.0F;
                case NORTH -> 180.0F;
                case EAST -> 270.0F;
                default -> 180.0F;
            };
            state.scale = getEntityScale(id);
        } catch (Throwable throwable) {
            state.entityState = null;
            OpenBlocks.LOGGER.debug("Failed to extract trophy entity {}: {}", id, throwable.getMessage());
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (state.entityState == null) return;
        poseStack.pushPose();
        poseStack.translate(0.5, 0.25, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yaw));
        poseStack.scale(state.scale, state.scale, state.scale);
        try {
            this.dispatcher.submit(state.entityState, cameraState, 0, 0, 0, poseStack, collector);
        } catch (Throwable throwable) {
            OpenBlocks.LOGGER.debug("Failed to submit trophy entity: {}", throwable.getMessage());
        } finally {
            poseStack.popPose();
        }
    }

    @Nullable
    private static Entity getOrCreateEntity(Identifier id, Level level) {
        Entity existing = ENTITY_CACHE.get(id);
        if (existing != null && existing.level() == level) return existing;
        Entity created = null;
        try {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
            if (type != null) created = type.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        } catch (Throwable throwable) {
            OpenBlocks.LOGGER.warn("Failed to instantiate trophy entity {}: {}", id, throwable.getMessage());
        }
        ENTITY_CACHE.put(id, created);
        return created;
    }

    private static float getEntityScale(Identifier id) {
        return switch (id.getPath()) {
            case "ghast" -> 0.12F;
            case "elder_guardian" -> 0.2F;
            case "enderman", "iron_golem", "wither_skeleton" -> 0.3F;
            case "slime", "magma_cube" -> 0.55F;
            default -> 0.4F;
        };
    }
}
