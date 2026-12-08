# Fabric 1.21.1 + MojMap Verified Cheatsheet (`openblocks`)

All snippets below are verified against Minecraft `1.21.1` (Official Mojang Mappings + Parchment `2024.11.17`) and Fabric API `0.116.19+1.21.1`.

---

## 1. Registry (`Registry.register` with `BuiltInRegistries`)

```java
public static <T extends Block> T registerBlock(String name, T block) {
    return Registry.register(BuiltInRegistries.BLOCK, OpenBlocks.id(name), block);
}

public static <T extends Item> T registerItem(String name, T item) {
    return Registry.register(BuiltInRegistries.ITEM, OpenBlocks.id(name), item);
}

public static <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(
    String name,
    BlockEntityType.BlockEntitySupplier<T> factory,
    Block... blocks
) {
    return Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        OpenBlocks.id(name),
        BlockEntityType.Builder.of(factory, blocks).build(null)
    );
}
```

---

## 2. `DataComponentType<T>` (Immutable `record` + `Codec` + `StreamCodec`)

```java
public record SampleData(int value, boolean active) {
    public static final Codec<SampleData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.INT.fieldOf("value").forGetter(SampleData::value),
            Codec.BOOL.fieldOf("active").forGetter(SampleData::active)
        ).apply(instance, SampleData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SampleData> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SampleData::value,
            ByteBufCodecs.BOOL, SampleData::active,
            SampleData::new
        );
}

public static final DataComponentType<SampleData> SAMPLE_DATA = Registry.register(
    BuiltInRegistries.DATA_COMPONENT_TYPE,
    OpenBlocks.id("sample_data"),
    DataComponentType.<SampleData>builder()
        .persistent(SampleData.CODEC)
        .networkSynchronized(SampleData.STREAM_CODEC)
        .build()
);
```

---

## 3. `ResourceCondition` (`MapCodec` + `ResourceConditions.register`)

```java
public record FeatureEnabledResourceCondition(String feature) implements ResourceCondition {
    public static final ResourceLocation ID = OpenBlocks.id("feature_enabled");
    public static final MapCodec<FeatureEnabledResourceCondition> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
            Codec.STRING.fieldOf("feature").forGetter(FeatureEnabledResourceCondition::feature)
        ).apply(instance, FeatureEnabledResourceCondition::new)
    );
    public static final ResourceConditionType<FeatureEnabledResourceCondition> TYPE =
        ResourceConditionType.create(ID, CODEC);

    public static void register() {
        ResourceConditions.register(TYPE);
    }

    @Override
    public ResourceConditionType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean test(@Nullable HolderLookup.Provider registryLookup) {
        return OpenBlocksConfig.isFeatureEnabled(feature);
    }
}
```

In DataGen (`FabricRecipeProvider`):
```java
ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.EXAMPLE)
    // ...
    .save(withConditions(exporter, new FeatureEnabledResourceCondition("example")));
```

---

## 4. Networking (`PayloadTypeRegistry` + `ServerPlayNetworking` / `ClientPlayNetworking`)

```java
public record ExamplePayload(BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ExamplePayload> TYPE =
        new CustomPacketPayload.Type<>(OpenBlocks.id("example"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExamplePayload> STREAM_CODEC =
        StreamCodec.composite(BlockPos.STREAM_CODEC, ExamplePayload::pos, ExamplePayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

// Common init:
PayloadTypeRegistry.playC2S().register(ExamplePayload.TYPE, ExamplePayload.STREAM_CODEC);
ServerPlayNetworking.registerGlobalReceiver(ExamplePayload.TYPE, (payload, context) -> {
    ServerPlayer player = context.player();
    context.server().execute(() -> {
        // Server-authoritative validation & action
    });
});

// Client (src/client/java/):
ClientPlayNetworking.send(new ExamplePayload(pos));
```

---

## 5. Fluid Transfer API (`FluidStorage.SIDED` + `SingleFluidStorage` in Droplets)

Remember: **`1 Bucket = 81,000 droplets`**, **`1 mB = 81 droplets`**, **`1 XP = 20 mB = 1,620 droplets`**.

```java
// Inside BlockEntity:
private final SingleFluidStorage fluidStorage = SingleFluidStorage.withFixedCapacity(
    FluidConstants.BUCKET * 16L,
    this::onFluidChanged
);

public Storage<FluidVariant> getFluidStorage(@Nullable Direction side) {
    return fluidStorage;
}

// In BlockEntityType registration (common init):
FluidStorage.SIDED.registerForBlockEntity(
    (blockEntity, side) -> blockEntity.getFluidStorage(side),
    ModBlockEntities.TANK
);
```

---

## 6. Data Attachments (`AttachmentRegistry`)

```java
public static final AttachmentType<Boolean> GLIDER_DEPLOYED = AttachmentRegistry.create(
    OpenBlocks.id("glider_deployed"),
    builder -> builder
        .initializer(() -> false)
        .persistent(Codec.BOOL)
        .copyOnDeath()
);
```
