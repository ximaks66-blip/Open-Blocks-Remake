package com.openblocks.client.feature.skyblock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.openblocks.feature.skyblock.SkyBlock;
import com.openblocks.feature.skyblock.SkyBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

/**
 * Renders exposed faces of active {@link SkyBlock}s using {@link RenderType#endPortal()} without stencil buffer usage.
 */
public class SkyBlockEntityRenderer implements BlockEntityRenderer<SkyBlockEntity> {
    public SkyBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(
        SkyBlockEntity blockEntity,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof SkyBlock skyBlock) || !skyBlock.isActive(state)) {
            return;
        }
        Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }

        BlockPos pos = blockEntity.getBlockPos();
        Matrix4f pose = poseStack.last().pose();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.endPortal());

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            if (Block.shouldRenderFace(state, level, pos, direction, neighborPos)) {
                renderFace(pose, consumer, direction);
            }
        }
    }

    private static void renderFace(Matrix4f pose, VertexConsumer consumer, Direction direction) {
        switch (direction) {
            case NORTH -> {
                consumer.addVertex(pose, 1.0F, 0.0F, 0.0F);
                consumer.addVertex(pose, 0.0F, 0.0F, 0.0F);
                consumer.addVertex(pose, 0.0F, 1.0F, 0.0F);
                consumer.addVertex(pose, 1.0F, 1.0F, 0.0F);
            }
            case SOUTH -> {
                consumer.addVertex(pose, 0.0F, 0.0F, 1.0F);
                consumer.addVertex(pose, 1.0F, 0.0F, 1.0F);
                consumer.addVertex(pose, 1.0F, 1.0F, 1.0F);
                consumer.addVertex(pose, 0.0F, 1.0F, 1.0F);
            }
            case WEST -> {
                consumer.addVertex(pose, 0.0F, 0.0F, 0.0F);
                consumer.addVertex(pose, 0.0F, 0.0F, 1.0F);
                consumer.addVertex(pose, 0.0F, 1.0F, 1.0F);
                consumer.addVertex(pose, 0.0F, 1.0F, 0.0F);
            }
            case EAST -> {
                consumer.addVertex(pose, 1.0F, 0.0F, 1.0F);
                consumer.addVertex(pose, 1.0F, 0.0F, 0.0F);
                consumer.addVertex(pose, 1.0F, 1.0F, 0.0F);
                consumer.addVertex(pose, 1.0F, 1.0F, 1.0F);
            }
            case DOWN -> {
                consumer.addVertex(pose, 0.0F, 0.0F, 0.0F);
                consumer.addVertex(pose, 1.0F, 0.0F, 0.0F);
                consumer.addVertex(pose, 1.0F, 0.0F, 1.0F);
                consumer.addVertex(pose, 0.0F, 0.0F, 1.0F);
            }
            case UP -> {
                consumer.addVertex(pose, 0.0F, 1.0F, 1.0F);
                consumer.addVertex(pose, 1.0F, 1.0F, 1.0F);
                consumer.addVertex(pose, 1.0F, 1.0F, 0.0F);
                consumer.addVertex(pose, 0.0F, 1.0F, 0.0F);
            }
        }
    }
}
