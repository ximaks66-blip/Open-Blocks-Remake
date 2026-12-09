package com.openblocks.client.feature.glider;

import com.mojang.blaze3d.vertex.PoseStack;
import com.openblocks.OpenBlocks;
import com.openblocks.feature.glider.GliderHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

/** Layer for the deployed glider, submitted with the player's extracted render state. */
@SuppressWarnings("rawtypes")
public final class GliderFeatureRenderer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(OpenBlocks.id("hang_glider"), "main");
    private static final Identifier TEXTURE = OpenBlocks.id("textures/entity/hang_glider.png");
    private final Model<AvatarRenderState> glider;

    @SuppressWarnings("unchecked")
    public GliderFeatureRenderer(RenderLayerParent<?, ?> parent, ModelPart root) {
        super((RenderLayerParent<AvatarRenderState, PlayerModel>) parent);
        this.glider = new Model<>(root);
    }

    public static LayerDefinition createLayerDefinition() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-24.0F, -1.0F, -8.0F, 24.0F, 1.0F, 16.0F),
            PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.08F));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 0).mirror()
            .addBox(0.0F, -1.0F, -8.0F, 24.0F, 1.0F, 16.0F),
            PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.08F));
        root.addOrReplaceChild("cross_bar", CubeListBuilder.create().texOffs(0, 17)
            .addBox(-1.0F, 0.0F, -10.0F, 2.0F, 2.0F, 20.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight,
                       AvatarRenderState state, float limbSwing, float limbSwingAmount) {
        Entity entity = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(state.id);
        if (!(entity instanceof net.minecraft.world.entity.player.Player player) || !GliderHandler.isDeployed(player)) return;
        poseStack.pushPose();
        poseStack.translate(0.0F, -0.55F, 0.0F);
        if (state.isCrouching) poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(15.0F));
        collector.submitModel(this.glider, state, poseStack, RenderTypes.entityCutout(TEXTURE), packedLight,
            net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0xFFFFFFFF, null, 0, null);
        poseStack.popPose();
    }

    private static final class Model<S extends net.minecraft.client.renderer.entity.state.EntityRenderState>
        extends EntityModel<S> {
        private Model(ModelPart root) { super(root); }
    }
}
