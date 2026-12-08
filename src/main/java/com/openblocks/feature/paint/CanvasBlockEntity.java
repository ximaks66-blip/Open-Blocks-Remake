package com.openblocks.feature.paint;

import com.openblocks.core.registry.ModBlockEntities;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

/**
 * Stores 6 per-face RGB colors for {@link CanvasBlock} and pushes chunk model updates via {@link ModelData}.
 */
public class CanvasBlockEntity extends BlockEntity {
    public static final int DEFAULT_COLOR = 0xFFFFFF;
    public static final ModelProperty<int[]> FACE_COLORS = new ModelProperty<>();

    private static final String TAG_FACE_COLORS = "FaceColors";

    private final int[] faceColors = new int[6];

    public CanvasBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CANVAS.get(), pos, state);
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
        requestModelDataUpdate();
        if (this.level != null) {
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder()
            .with(FACE_COLORS, Arrays.copyOf(this.faceColors, this.faceColors.length))
            .build();
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
        super.onDataPacket(net, pkt, lookupProvider);
        requestModelDataUpdate();
        if (this.level != null) {
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putIntArray(TAG_FACE_COLORS, this.faceColors);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_FACE_COLORS)) {
            int[] loaded = tag.getIntArray(TAG_FACE_COLORS);
            for (int i = 0; i < Math.min(this.faceColors.length, loaded.length); i++) {
                this.faceColors[i] = loaded[i] & 0xFFFFFF;
            }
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
