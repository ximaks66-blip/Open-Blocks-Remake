package com.openblocks.feature.trophy;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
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

public class TrophyBlockEntity extends BlockEntity {
    public static final Identifier DEFAULT_ENTITY_TYPE = Identifier.withDefaultNamespace("chicken");

    private static final String TAG_ENTITY_TYPE = "EntityType";
    private static final String TAG_LAST_ACTIVATED = "LastActivated";

    private Identifier entityTypeId = DEFAULT_ENTITY_TYPE;
    private long lastActivatedGameTime = Long.MIN_VALUE;

    public TrophyBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TROPHY.get(), pos, state);
    }

    public Identifier getEntityTypeId() {
        return entityTypeId;
    }

    public void setEntityTypeId(Identifier entityTypeId) {
        Identifier valid = BuiltInRegistries.ENTITY_TYPE.containsKey(entityTypeId)
                ? entityTypeId
                : DEFAULT_ENTITY_TYPE;
        if (!this.entityTypeId.equals(valid)) {
            this.entityTypeId = valid;
            setChanged();
            if (level != null && !level.isClientSide()) {
                BlockState state = getBlockState();
                level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
            }
        }
    }

    public boolean activate(Player player) {
        if (level == null || level.isClientSide()) {
            return false;
        }

        playTrophySound();

        long gameTime = level.getGameTime();
        long cooldown = Config.TROPHY_COOLDOWN_TICKS.get();
        if (lastActivatedGameTime != Long.MIN_VALUE && (gameTime - lastActivatedGameTime) < cooldown) {
            return false;
        }

        lastActivatedGameTime = gameTime;
        setChanged();
        executeSignatureAction(player);
        return true;
    }

    private void playTrophySound() {
        if (level == null) {
            return;
        }
        String soundPath = switch (entityTypeId.getPath()) {
            case "chicken" -> "entity.chicken.ambient";
            case "creeper" -> "entity.creeper.primed";
            case "skeleton" -> "entity.skeleton.ambient";
            case "cow" -> "entity.cow.ambient";
            case "pig" -> "entity.pig.ambient";
            case "spider" -> "entity.spider.ambient";
            case "zombie" -> "entity.zombie.ambient";
            case "enderman" -> "entity.enderman.ambient";
            case "blaze" -> "entity.blaze.ambient";
            case "villager" -> "entity.villager.ambient";
            case "squid" -> "entity.squid.ambient";
            case "wolf" -> "entity.wolf.ambient";
            default -> "entity.experience_orb.pickup";
        };
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.fromNamespaceAndPath("minecraft", soundPath));
        level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.8F, 1.0F);
    }

    private void executeSignatureAction(Player player) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        switch (entityTypeId.getPath()) {
            case "chicken" -> spawnDrop(new ItemStack(Items.EGG));
            case "cow" -> spawnDrop(new ItemStack(Items.LEATHER));
            case "pig" -> spawnDrop(new ItemStack(Items.PORKCHOP));
            case "skeleton" -> spawnDrop(new ItemStack(Items.BONE));
            case "squid" -> spawnDrop(new ItemStack(Items.INK_SAC));
            case "creeper" -> serverLevel.sendParticles(
                    ParticleTypes.EXPLOSION,
                    worldPosition.getX() + 0.5,
                    worldPosition.getY() + 0.7,
                    worldPosition.getZ() + 0.5,
                    3, 0.15, 0.15, 0.15, 0.02);
            case "blaze" -> serverLevel.sendParticles(
                    ParticleTypes.FLAME,
                    worldPosition.getX() + 0.5,
                    worldPosition.getY() + 0.6,
                    worldPosition.getZ() + 0.5,
                    8, 0.2, 0.2, 0.2, 0.02);
            case "enderman" -> serverLevel.sendParticles(
                    ParticleTypes.PORTAL,
                    worldPosition.getX() + 0.5,
                    worldPosition.getY() + 0.6,
                    worldPosition.getZ() + 0.5,
                    12, 0.2, 0.2, 0.2, 0.05);
            default -> serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    worldPosition.getX() + 0.5,
                    worldPosition.getY() + 0.6,
                    worldPosition.getZ() + 0.5,
                    5, 0.2, 0.2, 0.2, 0.02);
        }
    }

    private void spawnDrop(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return;
        }
        ItemEntity itemEntity = new ItemEntity(
                level,
                worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.6,
                worldPosition.getZ() + 0.5,
                stack);
        itemEntity.setDefaultPickUpDelay();
        level.addFreshEntity(itemEntity);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString(TAG_ENTITY_TYPE, entityTypeId.toString());
        if (lastActivatedGameTime != Long.MIN_VALUE) {
            output.putLong(TAG_LAST_ACTIVATED, lastActivatedGameTime);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        if (input.getString(TAG_ENTITY_TYPE).isPresent()) {
            Identifier parsed = Identifier.tryParse(input.getStringOr(TAG_ENTITY_TYPE, ""));
            entityTypeId = (parsed != null && BuiltInRegistries.ENTITY_TYPE.containsKey(parsed))
                    ? parsed
                    : DEFAULT_ENTITY_TYPE;
        }
        lastActivatedGameTime = input.getLong(TAG_LAST_ACTIVATED).orElse(Long.MIN_VALUE);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putString(TAG_ENTITY_TYPE, entityTypeId.toString());
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModDataComponents.TROPHY_DATA.get(), new TrophyData(entityTypeId));
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);
        TrophyData data = componentInput.get(ModDataComponents.TROPHY_DATA.get());
        if (data != null) {
            entityTypeId = BuiltInRegistries.ENTITY_TYPE.containsKey(data.entityTypeId())
                    ? data.entityTypeId()
                    : DEFAULT_ENTITY_TYPE;
        }
    }
}
