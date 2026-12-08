package com.openblocks.client.feature.glider;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.openblocks.OpenBlocks;
import com.openblocks.feature.glider.GliderHandler;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-only player render layer drawing the deployed Hang Glider wings above the player.
 */
public class GliderFeatureRenderer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public static final ModelLayerLocation LAYER_LOCATION =
        new ModelLayerLocation(OpenBlocks.id("hang_glider"), "main");
    private static final ResourceLocation TEXTURE = OpenBlocks.id("textures/entity/hang_glider.png");

    private final ModelPart root;

    public GliderFeatureRenderer(
        RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer,
        ModelPart root
    ) {
        super(renderer);
        this.root = root;
    }

    public static LayerDefinition createLayerDefinition() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partDef = mesh.getRoot();

        partDef.addOrReplaceChild(
            "left_wing",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-24.0F, -1.0F, -8.0F, 24.0F, 1.0F, 16.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.08F)
        );
        partDef.addOrReplaceChild(
            "right_wing",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .mirror()
                .addBox(0.0F, -1.0F, -8.0F, 24.0F, 1.0F, 16.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.08F)
        );
        partDef.addOrReplaceChild(
            "cross_bar",
            CubeListBuilder.create()
                .texOffs(0, 17)
                .addBox(-1.0F, 0.0F, -10.0F, 2.0F, 2.0F, 20.0F),
            PartPose.ZERO
        );

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void render(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        AbstractClientPlayer player,
        float limbSwing,
        float limbSwingAmount,
        float partialTick,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        if (!GliderHandler.isDeployed(player)) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.0F, -0.55F, 0.0F);
        if (player.isShiftKeyDown()) {
            poseStack.mulPose(Axis.XP.rotationDegrees(15.0F));
        }
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.root.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
