# NeoForge 26.1.2 API Cheatsheet

Target artifacts resolved from the MDK configuration: Minecraft 26.1.2, NeoForge 26.1.2.130, ModDevGradle 2.0.149, Gradle 9.2.1, Java 25 (Temurin 25.0.5.1).

## Verified target signatures

The entries below were checked against the resolved `minecraft-patched-26.1.2.130-merged.jar`, Minecraft sources, and NeoForge 26.1.2.130 sources/JAR. Project compilation succeeds against these artifacts.

### Identifiers and level access

~~~java
import net.minecraft.resources.Identifier;

Identifier id = Identifier.fromNamespaceAndPath("openblocks", "example");
boolean clientSide = level.isClientSide();
RandomSource random = level.getRandom();
~~~

The 26.1.2 Level exposes isClientSide() and getRandom(). The 1.21.1 public fields are no longer accessible.

### Item interactions

Item#use(Level, Player, InteractionHand) returns InteractionResult in 26.1.2. The old InteractionResultHolder<ItemStack> return type is gone. The item stack is obtained from the player's hand.

~~~java
@Override
public InteractionResult use(Level level, Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    return stack.isEmpty() ? InteractionResult.PASS : InteractionResult.SUCCESS;
}
~~~

### Block entity persistence

BlockEntity#saveAdditional and loadAdditional now use ValueOutput and ValueInput, not CompoundTag.

~~~java
@Override
protected void saveAdditional(ValueOutput output) {
    super.saveAdditional(output);
    output.putInt("counter", counter);
}

@Override
protected void loadAdditional(ValueInput input) {
    super.loadAdditional(input);
    counter = input.getIntOr("counter", 0);
}
~~~

List and registry values should use the corresponding ValueInput/ValueOutput codec APIs rather than the removed CompoundTag signatures.

### Game rules, build height, and bed rules

Game rules now live in `net.minecraft.world.level.gamerules.GameRules`; `ServerLevel#getGameRules().get(GameRules.KEEP_INVENTORY)` reads the keep-inventory rule. Build-height accessors are `LevelHeightAccessor#getMinY()` and `getMaxY()`.

Sleeping behavior is driven by `EnvironmentAttributes.BED_RULE`. Read the location-specific rule from `level.environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, pos)` and use `BedRule#canSleep(Level)`; the old `DimensionType#natural()` and `Level#isDay()` helpers are absent.

### Player messages and positions

`Player#sendSystemMessage(Component)` replaces the removed `displayClientMessage`; `ServerPlayer#sendSystemMessage(Component, boolean)` supports action-bar delivery. Entity positioning now uses `setPos(x, y, z)`, `setYRot(yaw)`, and `setXRot(pitch)` instead of the removed `moveTo(x, y, z, yaw, pitch)`.

### Block entity and entity type registration

BlockEntityType.Builder is absent from the 26.1.2 game artifact. BlockEntityType accepts a factory and valid blocks directly:

~~~java
new BlockEntityType<>(ExampleBlockEntity::new, EXAMPLE_BLOCK);
~~~

EntityType.Builder#build takes a ResourceKey<EntityType<?>> rather than a string.

### Capabilities and inventory transactions

NeoForge capabilities now expose ResourceHandler<ItemResource> and ResourceHandler<FluidResource> through Capabilities.Item and Capabilities.Fluid. Mutations take a TransactionContext; commit with Transaction#commit() and let an uncommitted transaction roll back.

~~~java
try (Transaction transaction = Transaction.openRoot()) {
    int inserted = handler.insert(slot, resource, amount, transaction);
    if (inserted == amount) {
        transaction.commit();
    }
}
~~~

The old IItemHandler/IFluidHandler capability registrations do not match the 26.1.2 capability types. NeoForge still ships deprecated legacy handler interfaces, but those are not the capability payloads. For item capabilities, the provider receives an `ItemAccess`; mutate the underlying stack through `ItemAccess` transactions rather than changing the temporary `ItemStack` argument.

This port keeps legacy slot/tank view adapters for existing menu and machine internals. NeoForge marks those adapter interfaces and methods for removal, so `compileJava` reports deprecation/removal warnings; new capability payloads remain on `ResourceHandler` and transactional `ItemAccess`.

### Registry IDs and DataGen

Block registrations require a `BlockBehaviour.Properties` instance carrying the matching `ResourceKey<Block>` through `setId`. Item properties also need the item's registry key; NeoForge's `DeferredRegister.Items.registerItem` and `registerSimpleBlockItem` supply it. The project uses small helpers around these APIs to keep registry IDs consistent.

`GatherDataEvent` is abstract. Subscribe separately to `GatherDataEvent.Client` and `GatherDataEvent.Server`. Model and language providers use the client distribution and the vanilla 26.1 `ModelProvider`, `BlockModelGenerators`, and `ItemModelGenerators`; common recipe, loot, and tag providers are shared. Keep client DataGen classes in `/client/` packages so server source does not import client APIs.

### GameTests

Use NeoForge's mod-bus `RegisterGameTestsEvent` to register a test environment and direct `GameTestInstance` entries. `TestFunctionLoader` runs during built-in registry bootstrap, before the mod constructor, so registering a loader during mod initialization is too late. `GameTestInstance` requires `run(GameTestHelper)`, `codec()`, and a test description; the registered runtime instances execute callbacks directly.

### Rendering and GUI

The target game uses `GuiGraphicsExtractor`, `BlockEntityRenderState`, and `SubmitNodeCollector`; `GuiGraphics` and direct draw callbacks from 1.21.1 no longer apply. Entity and block-entity renderers extract state and submit deferred geometry. The Building Guide preview submits line geometry through the collector and retains no `VertexBuffer`. The model tint and item model APIs also changed; verify visual output in a client when migrating any additional custom model behavior.

## Project verification state

Verified with Java 25 against the resolved target artifacts:

- `compileJava` — passed.
- `test` — passed on JUnit 5.
- `runData` — passed for block/item models, blockstates, recipes, loot tables, tags, `en_us`, and `ru_ru`.
- `runGameTestServer` — passed; all 33 OpenBlocks tests and the built-in always-pass test succeeded.
- `build` — passed and produced `build/libs/openblocks-0.2.0-beta.1+mc26.1.2.jar`.
- Dist safety audit — no `net.minecraft.client` or Fabric client imports outside `/client/` packages.
- VertexBuffer audit — no source references remain.

The client launch and visual smoke test have not been run. Optional Curios, JEI, and Jade artifacts resolve and compile from their `compileOnly` configurations; their in-game plugin behavior has not been tested with those mods installed.
