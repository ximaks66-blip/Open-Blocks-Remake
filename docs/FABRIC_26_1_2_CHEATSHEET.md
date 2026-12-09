# Fabric 26.1.2 / Java 25 API Cheatsheet

The snippets below are taken from code that compiles and is exercised by `compileJava`, `compileClientJava`, DataGen, or GameTests in this branch. Do not reuse 1.21.1 signatures without checking the 26.1.2 sources.

## Toolchain and names

- Minecraft is unobfuscated: use `net.minecraft.resources.Identifier`, for example `Identifier.fromNamespaceAndPath("openblocks", path)`. Do not configure mappings or Loom remapping.
- Loom plugin: `net.fabricmc.fabric-loom` `1.18.2`; the wrapper pins Gradle `9.9.3`; Java compile release is `25`.
- Use Gradle `implementation` for Fabric Loader/API and `compileOnly` for optional integrations. In this branch the optional mods are not present in the runtime GameTest/server launch.

## Registry identifiers are required before construction

In 26.1.2 a block or item properties object needs its registry key before the `Block`/`Item` constructor resolves description/drop/model identifiers:

```java
BlockBehaviour.Properties blockProperties(String name) {
    return BlockBehaviour.Properties.of().setId(
        ResourceKey.create(Registries.BLOCK, OpenBlocks.id(name))
    );
}

Item.Properties itemProperties(String name) {
    return new Item.Properties().setId(
        ResourceKey.create(Registries.ITEM, OpenBlocks.id(name))
    );
}
```

The live helpers in `ModBlocks`/`ModItems` also support copied vanilla block properties and preserve each variant's actual registry name.

## Block-entity persistence and immutable render data

Override the 26.1.2 value APIs, rather than `saveAdditional(CompoundTag)`/`load(CompoundTag)`:

```java
@Override
protected void saveAdditional(ValueOutput output) {
    super.saveAdditional(output);
    output.putIntArray("FaceColors", faceColors);
}

@Override
protected void loadAdditional(ValueInput input) {
    super.loadAdditional(input);
    if (input.getIntArray("FaceColors").isPresent()) {
        int[] loaded = input.getIntArray("FaceColors").orElseGet(() -> new int[0]);
        for (int i = 0; i < Math.min(faceColors.length, loaded.length); i++) {
            faceColors[i] = loaded[i] & 0xFFFFFF;
        }
    }
}
```

`RenderDataBlockEntity#getRenderData()` is injected by Fabric's block-view API. Return a detached snapshot; `CanvasBlockEntity` returns `Arrays.copyOf(faceColors, faceColors.length)` so renderer threads cannot observe the mutable backing array.

## Client renderer state and queued geometry

`BlockEntityRenderer<T, S>` uses a dedicated state object in this target. Create it with `createRenderState()`, copy all needed values in `extractRenderState(...)`, then submit immutable/deferred geometry via `SubmitNodeCollector` in `submit(...)`. Building Guide lines are submitted through `collector.submitCustomGeometry(...)`; this path owns no persistent `VertexBuffer`, so no manual GPU buffer close hooks are needed.

Fabric 26 client registrations use the current event packages (for example `net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry` and `LivingEntityRenderLayerRegistrationCallback`). Keep these registrations under `src/client/java/`.

## Networking

Payloads are records implementing `CustomPacketPayload`; define a `Type<T>` from an `Identifier` and a `StreamCodec<RegistryFriendlyByteBuf, T>`. Register each direction through `PayloadTypeRegistry.serverboundPlay()` / `clientboundPlay()` and receive C2S intents with `ServerPlayNetworking.registerGlobalReceiver`. Handlers schedule state changes on the server and validate feature flags, player distance, loaded positions, and parameters before touching the world.

## Current world clock and respawn configuration

The old `Level#getDayTime`/`setDayTime` pair is replaced by the clock manager. The following compiles in GameTests:

```java
var overworldClock = level.registryAccess()
    .lookupOrThrow(Registries.WORLD_CLOCK)
    .getOrThrow(WorldClocks.OVERWORLD);
long previous = level.getOverworldClockTime();
level.clockManager().setTotalTicks(overworldClock, 18_000L);
// restore in finally
level.clockManager().setTotalTicks(overworldClock, previous);
```

Player spawn points use `ServerPlayer.RespawnConfig` around `LevelData.RespawnData.of(...)`; compare `player.getRespawnConfig().respawnData().pos()`.

## GameTest helpers and delayed scenarios

- `GameTestHelper#getBlockEntity(pos, Type.class)` and `assertBlockEntityData(pos, Type.class, predicate, message)` require the expected class.
- The Fabric annotation exposes `maxTicks`, not Minecraft's legacy `timeoutTicks`; set it on tests whose delayed checks run beyond the default window.
- Fabric's test source set is `src/gametest/java` and resources such as `openblocks:empty_arena` belong in `src/gametest/resources/data/openblocks/structure/`.
- Entity movement uses `teleportTo(x, y, z)`; entity creation passes an `EntitySpawnReason`; `InteractionResult` is returned directly.

## Data generation

Current provider constructors consume `FabricPackOutput`; model APIs live under `net.minecraft.client.data.models`; blockstate generation uses `MultiVariantGenerator` / `PropertyDispatch`. Recipe providers extend `FabricRecipeProvider` through `createRecipeProvider(HolderLookup.Provider, RecipeOutput)` and use `ResourceKey<Recipe<?>>` ids. Generated files are written to `src/main/generated/` by `runDatagen`.

## Verified commands

```powershell
.\gradlew.bat compileJava compileClientJava test
.\gradlew.bat runDatagen
.\gradlew.bat runGameTest
.\gradlew.bat runServer --args="--nogui"
.\gradlew.bat build
```
