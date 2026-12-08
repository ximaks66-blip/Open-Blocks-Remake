package com.openblocks.client.feature.guide;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.openblocks.OpenBlocksConfig;
import com.openblocks.feature.guide.GuideBlockEntity;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.joml.Matrix4f;

/**
 * Client-only {@link BlockEntityRenderer} drawing cached {@link VertexBuffer} wireframes for Building Guides.
 */
public class GuideBlockEntityRenderer implements BlockEntityRenderer<GuideBlockEntity> {
    public GuideBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(
        GuideBlockEntity blockEntity,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    ) {
        if (!OpenBlocksConfig.isFeatureEnabled("building_guide")) {
            return;
        }
        VertexBuffer vbo = GuideVboManager.getOrBuild(blockEntity);
        if (vbo == null) {
            return;
        }
        ShaderInstance shader = GameRenderer.getPositionColorShader();
        if (shader == null) {
            return;
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        try {
            Matrix4f modelView = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(poseStack.last().pose());
            vbo.bind();
            vbo.drawWithShader(modelView, RenderSystem.getProjectionMatrix(), shader);
        } finally {
            VertexBuffer.unbind();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(GuideBlockEntity blockEntity) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
