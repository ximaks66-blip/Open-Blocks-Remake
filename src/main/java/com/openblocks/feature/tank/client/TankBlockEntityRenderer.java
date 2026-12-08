package com.openblocks.feature.tank.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.openblocks.feature.tank.TankBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Sodium/Iris-safe {@link BlockEntityRenderer} for {@link TankBlockEntity} using standard
 * {@link MultiBufferSource} and {@link RenderType#translucent()}.
 */
public class TankBlockEntityRenderer implements BlockEntityRenderer<TankBlockEntity> {
    private static final float INSET = 0.0625F;
    private static final float MAX_COORD = 1.0F - INSET;
    private static final float INNER_HEIGHT = 1.0F - 2.0F * INSET;

    public TankBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(
        TankBlockEntity blockEntity,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    ) {
        FluidStack fluid = blockEntity.getFluid();
        int capacity = blockEntity.getCapacity();
        if (fluid.isEmpty() || capacity <= 0) {
            return;
        }

        float fillRatio = Math.clamp((float) fluid.getAmount() / (float) capacity, 0.01F, 1.0F);
        float maxY = INSET + fillRatio * INNER_HEIGHT;

        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluid());
        ResourceLocation stillTexture = extensions.getStillTexture(fluid);
        TextureAtlasSprite sprite = Minecraft.getInstance()
            .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
            .apply(stillTexture);

        int tint = extensions.getTintColor(fluid);
        int alpha = (tint >>> 24) & 0xFF;
        if (alpha == 0) {
            alpha = 255;
        }
        int red = (tint >>> 16) & 0xFF;
        int green = (tint >>> 8) & 0xFF;
        int blue = tint & 0xFF;

        int fluidLight = Math.max(packedLight, fluid.getFluidType().getLightLevel(fluid) << 4);

        poseStack.pushPose();
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.translucent());

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        // Top face (+Y)
        addQuad(
            consumer, pose,
            INSET, maxY, INSET,
            INSET, maxY, MAX_COORD,
            MAX_COORD, maxY, MAX_COORD,
            MAX_COORD, maxY, INSET,
            u0, u1, v0, v1,
            red, green, blue, alpha, fluidLight, packedOverlay,
            0.0F, 1.0F, 0.0F
        );
        // Bottom face (-Y)
        addQuad(
            consumer, pose,
            INSET, INSET, MAX_COORD,
            INSET, INSET, INSET,
            MAX_COORD, INSET, INSET,
            MAX_COORD, INSET, MAX_COORD,
            u0, u1, v0, v1,
            red, green, blue, alpha, fluidLight, packedOverlay,
            0.0F, -1.0F, 0.0F
        );
        // North face (-Z)
        addQuad(
            consumer, pose,
            MAX_COORD, maxY, INSET,
            MAX_COORD, INSET, INSET,
            INSET, INSET, INSET,
            INSET, maxY, INSET,
            u0, u1, v0, v1,
            red, green, blue, alpha, fluidLight, packedOverlay,
            0.0F, 0.0F, -1.0F
        );
        // South face (+Z)
        addQuad(
            consumer, pose,
            INSET, maxY, MAX_COORD,
            INSET, INSET, MAX_COORD,
            MAX_COORD, INSET, MAX_COORD,
            MAX_COORD, maxY, MAX_COORD,
            u0, u1, v0, v1,
            red, green, blue, alpha, fluidLight, packedOverlay,
            0.0F, 0.0F, 1.0F
        );
        // West face (-X)
        addQuad(
            consumer, pose,
            INSET, maxY, INSET,
            INSET, INSET, INSET,
            INSET, INSET, MAX_COORD,
            INSET, maxY, MAX_COORD,
            u0, u1, v0, v1,
            red, green, blue, alpha, fluidLight, packedOverlay,
            -1.0F, 0.0F, 0.0F
        );
        // East face (+X)
        addQuad(
            consumer, pose,
            MAX_COORD, maxY, MAX_COORD,
            MAX_COORD, INSET, MAX_COORD,
            MAX_COORD, INSET, INSET,
            MAX_COORD, maxY, INSET,
            u0, u1, v0, v1,
            red, green, blue, alpha, fluidLight, packedOverlay,
            1.0F, 0.0F, 0.0F
        );

        poseStack.popPose();
    }

    private static void addQuad(
        VertexConsumer consumer,
        PoseStack.Pose pose,
        float x0, float y0, float z0,
        float x1, float y1, float z1,
        float x2, float y2, float z2,
        float x3, float y3, float z3,
        float u0, float u1, float v0, float v1,
        int r, int g, int b, int a,
        int light, int overlay,
        float nx, float ny, float nz
    ) {
        consumer.addVertex(pose, x0, y0, z0).setColor(r, g, b, a).setUv(u0, v0).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setUv(u0, v1).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setUv(u1, v1).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x3, y3, z3).setColor(r, g, b, a).setUv(u1, v0).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
