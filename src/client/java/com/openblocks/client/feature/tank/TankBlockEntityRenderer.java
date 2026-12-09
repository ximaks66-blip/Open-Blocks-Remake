package com.openblocks.client.feature.tank;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.openblocks.feature.tank.TankBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

/** Submits the XP fluid volume as translucent queued geometry. */
public final class TankBlockEntityRenderer implements BlockEntityRenderer<TankBlockEntity, TankBlockEntityRenderer.State> {
    private static final float INSET = 0.0625F;

    public static final class State extends BlockEntityRenderState {
        private float top;
        private int color;
    }

    public TankBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TankBlockEntity tank, State state, float partialTick, Vec3 cameraPos,
                                  net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderState.extractBase(tank, state, overlay);
        FluidVariant fluid = tank.getFluidVariant();
        long amount = tank.getAmountDroplets();
        long capacity = tank.getCapacityDroplets();
        if (fluid.isBlank() || amount <= 0 || capacity <= 0) {
            state.top = INSET;
            return;
        }
        float ratio = Math.clamp((float) amount / capacity, 0.0F, 1.0F);
        state.top = INSET + ratio * (1.0F - INSET * 2.0F);
        int color = FluidVariantRendering.getColor(fluid);
        state.color = color == 0 ? 0xFF72E800 : color;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (state.top <= INSET) return;
        int color = state.color;
        collector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, out) -> {
            float x0 = INSET, x1 = 1.0F - INSET, z0 = INSET, z1 = 1.0F - INSET, y0 = INSET, y1 = state.top;
            quad(out, pose, x0,y1,z0, x0,y1,z1, x1,y1,z1, x1,y1,z0, color);
            quad(out, pose, x0,y0,z1, x0,y0,z0, x1,y0,z0, x1,y0,z1, color);
            quad(out, pose, x1,y1,z0, x1,y0,z0, x0,y0,z0, x0,y1,z0, color);
            quad(out, pose, x0,y1,z1, x0,y0,z1, x1,y0,z1, x1,y1,z1, color);
            quad(out, pose, x0,y1,z0, x0,y0,z0, x0,y0,z1, x0,y1,z1, color);
            quad(out, pose, x1,y1,z1, x1,y0,z1, x1,y0,z0, x1,y1,z0, color);
        });
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose,
                             float x0,float y0,float z0, float x1,float y1,float z1,
                             float x2,float y2,float z2, float x3,float y3,float z3, int argb) {
        out.addVertex(pose,x0,y0,z0).setColor(argb);
        out.addVertex(pose,x1,y1,z1).setColor(argb);
        out.addVertex(pose,x2,y2,z2).setColor(argb);
        out.addVertex(pose,x3,y3,z3).setColor(argb);
    }
}
