package com.openblocks.client.feature.skyblock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.openblocks.feature.skyblock.SkyBlock;
import com.openblocks.feature.skyblock.SkyBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Renders exposed portal faces through the deferred collector, without stencil state. */
public final class SkyBlockEntityRenderer implements BlockEntityRenderer<SkyBlockEntity, SkyBlockEntityRenderer.State> {
    public static final class State extends BlockEntityRenderState {
        private boolean active;
        private int faceMask;
    }

    public SkyBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SkyBlockEntity entity, State state, float partialTick, Vec3 cameraPos,
                                  net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderState.extractBase(entity, state, overlay);
        BlockState blockState = entity.getBlockState();
        state.active = blockState.getBlock() instanceof SkyBlock skyBlock && skyBlock.isActive(blockState);
        state.faceMask = 0;
        if (!state.active || entity.getLevel() == null) return;
        BlockPos pos = entity.getBlockPos();
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            if (Block.shouldRenderFace(blockState, entity.getLevel().getBlockState(neighbor), direction)) {
                state.faceMask |= 1 << direction.ordinal();
            }
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!state.active) return;
        collector.submitCustomGeometry(poseStack, RenderTypes.endPortal(), (pose, out) -> {
            for (Direction direction : Direction.values()) {
                if ((state.faceMask & (1 << direction.ordinal())) != 0) renderFace(pose, out, direction);
            }
        });
    }

    private static void renderFace(PoseStack.Pose pose, VertexConsumer out, Direction direction) {
        float[][] coords = switch (direction) {
            case NORTH -> new float[][]{{1,0,0},{0,0,0},{0,1,0},{1,1,0}};
            case SOUTH -> new float[][]{{0,0,1},{1,0,1},{1,1,1},{0,1,1}};
            case WEST -> new float[][]{{0,0,0},{0,0,1},{0,1,1},{0,1,0}};
            case EAST -> new float[][]{{1,0,1},{1,0,0},{1,1,0},{1,1,1}};
            case DOWN -> new float[][]{{0,0,0},{1,0,0},{1,0,1},{0,0,1}};
            case UP -> new float[][]{{0,1,1},{1,1,1},{1,1,0},{0,1,0}};
        };
        float[][] uv = {{1,0},{0,0},{0,1},{1,1}};
        for (int i = 0; i < coords.length; i++) {
            out.addVertex(pose, coords[i][0], coords[i][1], coords[i][2]).setUv(uv[i][0], uv[i][1]);
        }
    }
}
