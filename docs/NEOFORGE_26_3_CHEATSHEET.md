# NeoForge 26.3 API Notes

Verified against the resolved Minecraft 26.3 / NeoForge 26.3.0.119 artifacts by `compileJava`, `runData`, GameTests, and dedicated-server startup.

## Runtime and identifiers

- Compile with Java 25. The resolved loader is FML 12.0.17.
- Use `net.minecraft.resources.Identifier`; construct mod IDs with `Identifier.fromNamespaceAndPath(...)` (see `OpenBlocks.id`).
- Use NeoForge `DeferredRegister` / `DeferredHolder` APIs for registries. `ModBlockEntities.GUIDE` accepts both Guide blocks; `SKY_BLOCK` accepts both Sky Block variants.

## Item and fluid transfer

- Block and item capabilities expose NeoForge `ResourceHandler<T>` resources. Item storage extends `ItemStacksResourceHandler`; portable fluid storage uses `ItemAccess`.
- Open a root `Transaction`, perform inserts/extracts, and `commit()` only after the complete operation succeeds. `TankItemFluidStorage` removes `FLUID_CONTENT` when empty, so empty Tank items can stack normally.
- Public item handlers validate their slot before insert. Machine code writes completed output through its own storage after validating capacity, while external capability inserts to output slots are rejected.
- `ModCapabilities` exposes block/item handlers and applies the owning feature flag at lookup time.

## Data components and codecs

- Register with `DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, modId)` and `registerComponentType(...)`.
- Supply both `persistent(Codec<T>)` and `networkSynchronized(StreamCodec<RegistryFriendlyByteBuf, T>)`.
- Store immutable records. Use `ItemContainerContents` for item payloads and defensively copy mutable inputs (`List.copyOf`, `ItemStack.copy`).

## Recipes, loot, tags, and models

- Register recipe and loot bootstrap providers from `GatherDataRegistryEntriesEvent` using `event.gatherFor(modId).recipe(...).lootTable(...)`.
- The 26.3 recipe provider extends `RecipeProvider` with `BootstrapContext<Recipe<?>>` and `BootstrapContext<Advancement>`.
- Use `ContextIntProviders.exactly(1)` for loot pool roll providers. `runData` generates loot and recipes which the 26.3 dedicated server loads successfully.
- Use `Tags.BlockItems.*.item()` for shared NeoForge block/item tags. Legacy `Tags.Items` fields such as `OBSIDIANS`, `GLASS_PANES`, `CHESTS_WOODEN`, and `COBBLESTONES` are deprecated for removal in 26.4.
- Use Minecraft `ColorCollection` selectors such as `Blocks.WOOL.pick(color)` and `Items.DYE.pick(color)` rather than removed per-color constants.

## Payloads and feature conditions

- Register `CustomPacketPayload` codecs with `PayloadRegistrar.playToServer` / `playToClient`.
- In C2S handlers, use `context.enqueueWork`, require `ServerPlayer`, check the feature flag, validate packet bounds, loaded position, the matching open menu, and squared distance (`<= 64.0`). Derive authoritative state from the server world.
- Implement `ICondition` with a `MapCodec`; use it on recipe outputs so disabling a feature suppresses the recipe without skipping registry entries.

## Client render and screens

- Register screens through `RegisterMenuScreensEvent` in client-distribution event subscribers.
- 26.3 renderers use render-state extraction and deferred submission. The Building Guide stores no `VertexBuffer`; do not issue direct OpenGL or stencil calls.

## Current verified project examples

- `src/main/java/com/openblocks/core/util/OpenBlocksItemStorage.java`
- `src/main/java/com/openblocks/feature/tank/TankItemFluidStorage.java`
- `src/main/java/com/openblocks/core/registry/ModDataComponents.java`
- `src/main/java/com/openblocks/datagen/DataGenerators.java`
- `src/main/java/com/openblocks/core/condition/FeatureEnabledCondition.java`
- `src/main/java/com/openblocks/core/network/ModNetworking.java`
