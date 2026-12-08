package com.openblocks.feature.skyblock.client;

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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class SkyBlockEntityRenderer implements BlockEntityRenderer<SkyBlockEntity, SkyBlockEntityRenderer.State> {
    public static final class State extends BlockEntityRenderState {
        private final boolean[] visibleFaces = new boolean[Direction.values().length];
    }

    public SkyBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(SkyBlockEntity blockEntity, State state, float partialTick, Vec3 cameraPos,
            net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        BlockState blockState = blockEntity.getBlockState();
        Level level = blockEntity.getLevel();
        boolean active = blockState.getBlock() instanceof SkyBlock skyBlock && skyBlock.isActive(blockState) && level != null;
        BlockPos pos = blockEntity.getBlockPos();
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            state.visibleFaces[direction.ordinal()] = active && Block.shouldRenderFace(
                level, pos, blockState, level.getBlockState(neighborPos), direction
            );
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        boolean any = false;
        for (boolean visible : state.visibleFaces) any |= visible;
        if (!any) return;
        collector.submitCustomGeometry(poseStack, RenderTypes.endPortal(), (pose, consumer) -> {
            for (Direction direction : Direction.values()) {
                if (state.visibleFaces[direction.ordinal()]) renderFace(pose, consumer, direction);
            }
        });
    }

    private static void renderFace(PoseStack.Pose pose, VertexConsumer consumer, Direction direction) {
        float[][] vertices = switch (direction) {
            case NORTH -> new float[][] {{1,0,0},{0,0,0},{0,1,0},{1,1,0}};
            case SOUTH -> new float[][] {{0,0,1},{1,0,1},{1,1,1},{0,1,1}};
            case WEST -> new float[][] {{0,0,0},{0,0,1},{0,1,1},{0,1,0}};
            case EAST -> new float[][] {{1,0,1},{1,0,0},{1,1,0},{1,1,1}};
            case DOWN -> new float[][] {{0,0,0},{1,0,0},{1,0,1},{0,0,1}};
            case UP -> new float[][] {{0,1,1},{1,1,1},{1,1,0},{0,1,0}};
        };
        for (float[] vertex : vertices) consumer.addVertex(pose, vertex[0], vertex[1], vertex[2]);
    }
}
