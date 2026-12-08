package com.openblocks.feature.gadgets;

import com.openblocks.core.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Stores projected {@link HeightMapData} for {@link ProjectorBlock}.
 */
public class ProjectorBlockEntity extends BlockEntity {
    private static final String TAG_MAP_DATA = "MapData";

    @Nullable
    private HeightMapData mapData;

    public ProjectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PROJECTOR, pos, state);
    }

    @Nullable
    public HeightMapData getMapData() {
        return this.mapData;
    }

    public void setMapData(@Nullable HeightMapData mapData) {
        this.mapData = mapData;
        setChanged();
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.mapData = null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.mapData != null) {
            HeightMapData.CODEC.encodeStart(NbtOps.INSTANCE, this.mapData)
                .result()
                .ifPresent(encoded -> tag.put(TAG_MAP_DATA, encoded));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_MAP_DATA)) {
            this.mapData = HeightMapData.CODEC.parse(NbtOps.INSTANCE, tag.get(TAG_MAP_DATA))
                .result()
                .orElse(null);
        } else {
            this.mapData = null;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
