package com.openblocks.feature.guide;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import java.util.function.Consumer;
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
 * Stores Building Guide shape, clamped dimensions, color, and notifies the client VBO cache on removal/unload.
 */
public class GuideBlockEntity extends BlockEntity {
    private static final String TAG_SHAPE = "Shape";
    private static final String TAG_SIZE_X = "SizeX";
    private static final String TAG_SIZE_Y = "SizeY";
    private static final String TAG_SIZE_Z = "SizeZ";
    private static final String TAG_COLOR = "Color";
    private static final String TAG_ACTIVE = "Active";

    @Nullable
    private static Consumer<BlockPos> clientVboReleaseHook;

    private GuideShape shape = GuideShape.SPHERE;
    private int sizeX = 8;
    private int sizeY = 8;
    private int sizeZ = 8;
    private int color = 0xFFFFFF;
    private boolean active = true;
    private int geometryVersion = 1;

    public GuideBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GUIDE.get(), pos, state);
    }

    public static void setClientVboReleaseHook(@Nullable Consumer<BlockPos> hook) {
        clientVboReleaseHook = hook;
    }

    public GuideShape getShape() {
        return this.shape;
    }

    public int getSizeX() {
        return this.sizeX;
    }

    public int getSizeY() {
        return this.sizeY;
    }

    public int getSizeZ() {
        return this.sizeZ;
    }

    public int getColor() {
        return this.color;
    }

    public boolean isActive() {
        return this.active;
    }

    public int getGeometryVersion() {
        return this.geometryVersion;
    }

    public void cycleShape() {
        applyValidatedConfig(this.shape.next(), this.sizeX, this.sizeY, this.sizeZ, this.color, this.active);
    }

    public void setColor(int rgb) {
        applyValidatedConfig(this.shape, this.sizeX, this.sizeY, this.sizeZ, rgb & 0xFFFFFF, this.active);
    }

    public void incrementUniformSize(int delta) {
        int max = Config.GUIDE_MAX_RADIUS.get();
        int next = this.sizeX + delta;
        if (next > max) {
            next = 1;
        }
        applyValidatedConfig(this.shape, next, next, next, this.color, this.active);
    }

    public void incrementAxis(Direction.Axis axis, int delta) {
        int max = Config.GUIDE_MAX_RADIUS.get();
        int nx = this.sizeX;
        int ny = this.sizeY;
        int nz = this.sizeZ;
        switch (axis) {
            case X -> nx = nx + delta > max ? 1 : nx + delta;
            case Y -> ny = ny + delta > max ? 1 : ny + delta;
            case Z -> nz = nz + delta > max ? 1 : nz + delta;
        }
        applyValidatedConfig(this.shape, nx, ny, nz, this.color, this.active);
    }

    public void applyValidatedConfig(
        GuideShape newShape,
        int reqX,
        int reqY,
        int reqZ,
        int newColor,
        boolean newActive
    ) {
        int maxRadius = Config.COMMON_SPEC.isLoaded() ? Config.GUIDE_MAX_RADIUS.get() : 32;
        GuideShape safeShape = newShape == null ? GuideShape.SPHERE : newShape;
        int safeX = Math.clamp(reqX, 1, maxRadius);
        int safeY = Math.clamp(reqY, 1, maxRadius);
        int safeZ = Math.clamp(reqZ, 1, maxRadius);
        int safeColor = newColor & 0xFFFFFF;
        if (this.shape == safeShape && this.sizeX == safeX && this.sizeY == safeY && this.sizeZ == safeZ
            && this.color == safeColor && this.active == newActive) return;
        this.shape = safeShape;
        this.sizeX = safeX;
        this.sizeY = safeY;
        this.sizeZ = safeZ;
        this.color = safeColor;
        this.active = newActive;
        this.geometryVersion++;
        setChanged();
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    private void releaseClientVbo() {
        if (this.level != null && this.level.isClientSide && clientVboReleaseHook != null) {
            clientVboReleaseHook.accept(this.worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        releaseClientVbo();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        releaseClientVbo();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(TAG_SHAPE, this.shape.ordinal());
        tag.putInt(TAG_SIZE_X, this.sizeX);
        tag.putInt(TAG_SIZE_Y, this.sizeY);
        tag.putInt(TAG_SIZE_Z, this.sizeZ);
        tag.putInt(TAG_COLOR, this.color);
        tag.putBoolean(TAG_ACTIVE, this.active);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        GuideShape[] shapes = GuideShape.values();
        int ordinal = tag.getInt(TAG_SHAPE);
        this.shape = shapes[Math.floorMod(ordinal, shapes.length)];
        int maxRadius = Config.COMMON_SPEC.isLoaded() ? Config.GUIDE_MAX_RADIUS.get() : 32;
        this.sizeX = Math.clamp(tag.getInt(TAG_SIZE_X), 1, maxRadius);
        this.sizeY = Math.clamp(tag.getInt(TAG_SIZE_Y), 1, maxRadius);
        this.sizeZ = Math.clamp(tag.getInt(TAG_SIZE_Z), 1, maxRadius);
        this.color = tag.contains(TAG_COLOR) ? tag.getInt(TAG_COLOR) : 0xFFFFFF;
        this.active = !tag.contains(TAG_ACTIVE) || tag.getBoolean(TAG_ACTIVE);
        this.geometryVersion++;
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
