package com.openblocks.feature.luggage.client;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.luggage.LuggageEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Client-only {@link LayerDefinition} model for {@link LuggageEntity} with walking leg animation.
 */
public class LuggageModel extends HierarchicalModel<LuggageEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
        new ModelLayerLocation(OpenBlocks.id("luggage"), "main");

    private final ModelPart root;
    private final ModelPart legFrontLeft;
    private final ModelPart legFrontRight;
    private final ModelPart legBackLeft;
    private final ModelPart legBackRight;

    public LuggageModel(ModelPart root) {
        this.root = root;
        this.legFrontLeft = root.getChild("leg_fl");
        this.legFrontRight = root.getChild("leg_fr");
        this.legBackLeft = root.getChild("leg_bl");
        this.legBackRight = root.getChild("leg_br");
    }

    public static LayerDefinition createLayerDefinition() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partDef = mesh.getRoot();

        partDef.addOrReplaceChild(
            "body",
            CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -10.0F, -4.0F, 12.0F, 8.0F, 8.0F),
            PartPose.offset(0.0F, 24.0F, 0.0F)
        );
        partDef.addOrReplaceChild(
            "lid",
            CubeListBuilder.create().texOffs(0, 16).addBox(-6.0F, -12.0F, -4.0F, 12.0F, 2.0F, 8.0F),
            PartPose.offset(0.0F, 24.0F, 0.0F)
        );
        partDef.addOrReplaceChild(
            "leg_fl",
            CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
            PartPose.offset(-4.0F, 22.0F, -2.5F)
        );
        partDef.addOrReplaceChild(
            "leg_fr",
            CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
            PartPose.offset(4.0F, 22.0F, -2.5F)
        );
        partDef.addOrReplaceChild(
            "leg_bl",
            CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
            PartPose.offset(-4.0F, 22.0F, 2.5F)
        );
        partDef.addOrReplaceChild(
            "leg_br",
            CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
            PartPose.offset(4.0F, 22.0F, 2.5F)
        );

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(
        LuggageEntity entity,
        float limbSwing,
        float limbSwingAmount,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        float swing = Mth.cos(limbSwing * 0.9F) * 1.2F * limbSwingAmount;
        this.legFrontLeft.xRot = swing;
        this.legBackRight.xRot = swing;
        this.legFrontRight.xRot = -swing;
        this.legBackLeft.xRot = -swing;
    }
}
