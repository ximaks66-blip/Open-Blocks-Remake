# NeoForge 1.21.1 Verified API Cheatsheet (`21.1.268`)

> All class names, method signatures, and generics below were verified against `build/moddev/artifacts/neoforge-21.1.268-sources.jar` (Minecraft `1.21.1` + Parchment `2024.11.17`).

---

## 1. Deferred Registers (`Blocks`, `Items`, `DataComponents`)

```java
package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistriesExample {
    public static final DeferredRegister.Blocks BLOCKS =
        DeferredRegister.createBlocks(OpenBlocks.MOD_ID);

    public static final DeferredRegister.Items ITEMS =
        DeferredRegister.createItems(OpenBlocks.MOD_ID);

    // Note: createDataComponents(String) is @Deprecated(forRemoval = true) in 1.21.1;
    // always pass Registries.DATA_COMPONENT_TYPE explicitly.
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, OpenBlocks.MOD_ID);

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
    }
}
```

---

## 2. Immutable `record` `DataComponentType<T>` (`Codec` + `StreamCodec`)

```java
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;

public record StoredXpData(int amountMb, int capacityMb) {
    public static final Codec<StoredXpData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        Codec.INT.fieldOf("amount_mb").forGetter(StoredXpData::amountMb),
        Codec.INT.fieldOf("capacity_mb").forGetter(StoredXpData::capacityMb)
    ).apply(inst, StoredXpData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoredXpData> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StoredXpData::amountMb,
            ByteBufCodecs.VAR_INT, StoredXpData::capacityMb,
            StoredXpData::new
        );
}

// Registration inside ModDataComponents:
// public static final DeferredHolder<DataComponentType<?>, DataComponentType<StoredXpData>> STORED_XP =
//     DATA_COMPONENTS.registerComponentType("stored_xp", builder -> builder
//         .persistent(StoredXpData.CODEC)
//         .networkSynchronized(StoredXpData.STREAM_CODEC));
```

---

## 3. Capabilities (`RegisterCapabilitiesEvent` + `invalidateCapabilities`)

`BlockEntity#getCapability` does **not** exist in 1.21.1. Register providers on the Mod Event Bus:

```java
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

// Register listener on modEventBus: modEventBus.addListener(ModCapabilities::register);
public static void register(RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(
        Capabilities.FluidHandler.BLOCK,
        ModBlockEntities.TANK.get(),
        (tankBe, side) -> tankBe.getFluidHandler(side)
    );
}

// Whenever block state or sided I/O config changes inside a BlockEntity:
// if (this.level != null && !this.level.isClientSide) {
//     this.level.invalidateCapabilities(this.worldPosition);
// }
```

---

## 4. Networking (`CustomPacketPayload` + `RegisterPayloadHandlersEvent`)

```java
import com.openblocks.OpenBlocks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public record ExampleDirectionPayload(boolean up) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ExampleDirectionPayload> TYPE =
        new CustomPacketPayload.Type<>(OpenBlocks.id("example_direction"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExampleDirectionPayload> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.BOOL, ExampleDirectionPayload::up,
            ExampleDirectionPayload::new
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(ExampleDirectionPayload payload, IPayloadContext context) {
        // PayloadRegistrar executes handlers on the main server thread by default.
        context.enqueueWork(() -> {
            var player = context.player();
            // Validate everything server-side!
        });
    }
}

// Inside ModNetworking (registered via modEventBus.addListener(ModNetworking::register)):
// PayloadRegistrar registrar = event.registrar("1");
// registrar.playToServer(
//     ExampleDirectionPayload.TYPE,
//     ExampleDirectionPayload.STREAM_CODEC,
//     ExampleDirectionPayload::handleOnServer
// );
```

---

## 5. Custom `ICondition` (`MapCodec` + `NeoForgeRegistries.Keys.CONDITION_CODECS`)

```java
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.openblocks.Config;
import net.neoforged.neoforge.common.conditions.ICondition;

public record FeatureEnabledCondition(String feature) implements ICondition {
    public static final MapCodec<FeatureEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
        Codec.STRING.fieldOf("feature").forGetter(FeatureEnabledCondition::feature)
    ).apply(inst, FeatureEnabledCondition::new));

    @Override
    public boolean test(IContext context) {
        return Config.isFeatureEnabled(this.feature);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}

// DeferredRegister key in 1.21.1:
// DeferredRegister<MapCodec<? extends ICondition>> CONDITION_CODECS =
//     DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, OpenBlocks.MOD_ID);
// Note: the backing Registry constant is NeoForgeRegistries.CONDITION_SERIALIZERS.
//
// In RecipeProvider#buildRecipes(RecipeOutput output):
// shapedRecipe.save(output.withConditions(new FeatureEnabledCondition("elevator")));
```

---

## 6. `BlockEntity` Serialization (`HolderLookup.Provider`)

```java
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ExampleBlockEntity extends BlockEntity {
    private int storedValue;

    public ExampleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("StoredValue", this.storedValue);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.storedValue = tag.getInt("StoredValue");
    }
}
```
