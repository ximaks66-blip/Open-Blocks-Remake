package com.openblocks.feature.paint;

import com.openblocks.core.registry.ModBlockEntities;
import java.util.Arrays;
import net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Stores 6 per-face RGB colors for {@link CanvasBlock} and exposes them via Fabric {@link RenderDataBlockEntity}.
 */
public class CanvasBlockEntity extends BlockEntity implements RenderDataBlockEntity {
    public static final int DEFAULT_COLOR = 0xFFFFFF;
    private static final String TAG_FACE_COLORS = "FaceColors";

    private final int[] faceColors = new int[6];

    public CanvasBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CANVAS, pos, state);
        Arrays.fill(this.faceColors, DEFAULT_COLOR);
    }

    public int getFaceColor(Direction face) {
        return this.faceColors[face.get3DDataValue()];
    }

    public void setFaceColor(Direction face, int rgb) {
        int idx = face.get3DDataValue();
        int clean = rgb & 0xFFFFFF;
        if (this.faceColors[idx] != clean) {
            this.faceColors[idx] = clean;
            notifyColorChanged();
        }
    }

    public void clearFace(Direction face) {
        setFaceColor(face, DEFAULT_COLOR);
    }

    public void clearAll() {
        boolean changed = false;
        for (int i = 0; i < this.faceColors.length; i++) {
            if (this.faceColors[i] != DEFAULT_COLOR) {
                this.faceColors[i] = DEFAULT_COLOR;
                changed = true;
            }
        }
        if (changed) {
            notifyColorChanged();
        }
    }

    private void notifyColorChanged() {
        setChanged();
        if (this.level != null) {
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    public Object getRenderData() {
        return Arrays.copyOf(this.faceColors, this.faceColors.length);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putIntArray(TAG_FACE_COLORS, this.faceColors);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        boolean changed = false;
        if (tag.contains(TAG_FACE_COLORS)) {
            int[] loaded = tag.getIntArray(TAG_FACE_COLORS);
            for (int i = 0; i < Math.min(this.faceColors.length, loaded.length); i++) {
                int clean = loaded[i] & 0xFFFFFF;
                if (this.faceColors[i] != clean) {
                    this.faceColors[i] = clean;
                    changed = true;
                }
            }
        }
        if (changed && this.level != null && this.level.isClientSide) {
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
