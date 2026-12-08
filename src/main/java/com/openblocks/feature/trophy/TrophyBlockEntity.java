package com.openblocks.feature.trophy;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Stores represented mob {@link ResourceLocation}, cooldown timestamp, and component drop persistence.
 */
public class TrophyBlockEntity extends BlockEntity {
    public static final ResourceLocation DEFAULT_ENTITY_TYPE = TrophyData.DEFAULT_ENTITY;

    private static final String TAG_ENTITY_TYPE = "EntityType";
    private static final String TAG_LAST_ACTIVATED = "LastActivated";

    private ResourceLocation entityTypeId = DEFAULT_ENTITY_TYPE;
    private long lastActivatedGameTime = Long.MIN_VALUE;

    public TrophyBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TROPHY, pos, state);
    }

    public ResourceLocation getEntityTypeId() {
        return this.entityTypeId;
    }

    public void setEntityTypeId(ResourceLocation entityTypeId) {
        ResourceLocation valid = BuiltInRegistries.ENTITY_TYPE.containsKey(entityTypeId)
            ? entityTypeId
            : DEFAULT_ENTITY_TYPE;
        if (!this.entityTypeId.equals(valid)) {
            this.entityTypeId = valid;
            setChanged();
            if (this.level != null && !this.level.isClientSide) {
                BlockState state = getBlockState();
                this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
            }
        }
    }

    public boolean activate(Player player) {
        if (this.level == null || this.level.isClientSide) {
            return false;
        }

        playTrophySound();

        long gameTime = this.level.getGameTime();
        long cooldown = OpenBlocksConfig.getData().trophyCooldownTicks;
        if (this.lastActivatedGameTime != Long.MIN_VALUE && (gameTime - this.lastActivatedGameTime) < cooldown) {
            return false;
        }

        this.lastActivatedGameTime = gameTime;
        setChanged();
        executeSignatureAction();
        return true;
    }

    private void playTrophySound() {
        if (this.level == null) {
            return;
        }
        SoundEvent sound = switch (this.entityTypeId.getPath()) {
            case "chicken" -> SoundEvents.CHICKEN_AMBIENT;
            case "creeper" -> SoundEvents.CREEPER_PRIMED;
            case "skeleton" -> SoundEvents.SKELETON_AMBIENT;
            case "cow" -> SoundEvents.COW_AMBIENT;
            case "pig" -> SoundEvents.PIG_AMBIENT;
            case "spider" -> SoundEvents.SPIDER_AMBIENT;
            case "zombie" -> SoundEvents.ZOMBIE_AMBIENT;
            case "enderman" -> SoundEvents.ENDERMAN_AMBIENT;
            case "blaze" -> SoundEvents.BLAZE_AMBIENT;
            case "villager" -> SoundEvents.VILLAGER_AMBIENT;
            case "squid" -> SoundEvents.SQUID_AMBIENT;
            case "wolf" -> SoundEvents.WOLF_AMBIENT;
            default -> SoundEvents.EXPERIENCE_ORB_PICKUP;
        };
        this.level.playSound(null, this.worldPosition, sound, SoundSource.BLOCKS, 0.8F, 1.0F);
    }

    private void executeSignatureAction() {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        switch (this.entityTypeId.getPath()) {
            case "chicken" -> spawnDrop(new ItemStack(Items.EGG));
            case "cow" -> spawnDrop(new ItemStack(Items.LEATHER));
            case "pig" -> spawnDrop(new ItemStack(Items.PORKCHOP));
            case "skeleton" -> spawnDrop(new ItemStack(Items.BONE));
            case "squid" -> spawnDrop(new ItemStack(Items.INK_SAC));
            case "creeper" -> serverLevel.sendParticles(
                ParticleTypes.EXPLOSION,
                this.worldPosition.getX() + 0.5,
                this.worldPosition.getY() + 0.7,
                this.worldPosition.getZ() + 0.5,
                3, 0.15, 0.15, 0.15, 0.02
            );
            case "blaze" -> serverLevel.sendParticles(
                ParticleTypes.FLAME,
                this.worldPosition.getX() + 0.5,
                this.worldPosition.getY() + 0.6,
                this.worldPosition.getZ() + 0.5,
                8, 0.2, 0.2, 0.2, 0.02
            );
            case "enderman" -> serverLevel.sendParticles(
                ParticleTypes.PORTAL,
                this.worldPosition.getX() + 0.5,
                this.worldPosition.getY() + 0.6,
                this.worldPosition.getZ() + 0.5,
                12, 0.2, 0.2, 0.2, 0.05
            );
            default -> serverLevel.sendParticles(
                ParticleTypes.HAPPY_VILLAGER,
                this.worldPosition.getX() + 0.5,
                this.worldPosition.getY() + 0.6,
                this.worldPosition.getZ() + 0.5,
                5, 0.2, 0.2, 0.2, 0.02
            );
        }
    }

    private void spawnDrop(ItemStack stack) {
        if (this.level == null || stack.isEmpty()) {
            return;
        }
        ItemEntity itemEntity = new ItemEntity(
            this.level,
            this.worldPosition.getX() + 0.5,
            this.worldPosition.getY() + 0.6,
            this.worldPosition.getZ() + 0.5,
            stack
        );
        itemEntity.setDefaultPickUpDelay();
        this.level.addFreshEntity(itemEntity);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString(TAG_ENTITY_TYPE, this.entityTypeId.toString());
        if (this.lastActivatedGameTime != Long.MIN_VALUE) {
            tag.putLong(TAG_LAST_ACTIVATED, this.lastActivatedGameTime);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_ENTITY_TYPE)) {
            ResourceLocation parsed = ResourceLocation.tryParse(tag.getString(TAG_ENTITY_TYPE));
            this.entityTypeId = (parsed != null && BuiltInRegistries.ENTITY_TYPE.containsKey(parsed))
                ? parsed
                : DEFAULT_ENTITY_TYPE;
        }
        this.lastActivatedGameTime = tag.contains(TAG_LAST_ACTIVATED)
            ? tag.getLong(TAG_LAST_ACTIVATED)
            : Long.MIN_VALUE;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putString(TAG_ENTITY_TYPE, this.entityTypeId.toString());
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModDataComponents.TROPHY_DATA, new TrophyData(this.entityTypeId));
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput componentInput) {
        super.applyImplicitComponents(componentInput);
        TrophyData data = componentInput.get(ModDataComponents.TROPHY_DATA);
        if (data != null) {
            this.entityTypeId = BuiltInRegistries.ENTITY_TYPE.containsKey(data.entityTypeId())
                ? data.entityTypeId()
                : DEFAULT_ENTITY_TYPE;
        }
    }
}
