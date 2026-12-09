# Fabric 26.3 / Java 25 API Cheatsheet

These examples come from code that compiles on this branch with Minecraft 26.3, Fabric API `0.169.0+26.3`, Loom `1.19.7`, and Java 25. Verify against the resolved Loom jars before applying them to later versions.

## Registry-key-based tag generation

Minecraft 26.3 `TagAppender<T>` accepts registry keys. `RegistryTagAppender` keeps the DataGen declarations readable while resolving each registered value to its key:

```java
new RegistryTagAppender<>(builder(tag), BuiltInRegistries.BLOCK)
    .add(ModBlocks.FAN)
    .add(ModBlocks.BEAR_TRAP);
```

## Recipe provider bootstrap contexts

`FabricRecipeProvider#createRecipeProvider` receives recipe and advancement bootstrap contexts. Pass both to vanilla `RecipeProvider`:

```java
protected RecipeProvider createRecipeProvider(
    HolderLookup.Provider registries,
    BootstrapContext<Recipe<?>> recipeOutput,
    BootstrapContext<Advancement> advancementOutput
) {
    return new RecipeProvider(recipeOutput, advancementOutput) {
        @Override
        public void buildRecipes() {
            // Add recipes through this.output.
        }
    };
}
```

## Loot roll providers

Integer loot rolls use `ContextIntProvider` and are passed as a holder:

```java
.setRolls(Holder.direct(new ConstantValue(1)))
```

The class is `net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue`.

## Color collections

Color-specific wool and dye fields were replaced by `ColorCollection` lookups:

```java
Item wool = Items.WOOL.pick(color);
Item dye = Items.DYE.pick(color);
```

## Client screen and pose APIs

The active screen is read from `Minecraft.gui`, and rotations use the `PoseStack` helpers:

```java
if (minecraft.gui.screen() != null) return;
poseStack.rotateDegrees(Axis.YP, yaw);
```

For submitted entity models, the 26.3 `OrderedSubmitNodeCollector#submitModel` overload takes a `UvMapping` and one trailing integer after its three lighting/color integers.

## Dynamic entity registry lookup

Vanilla `EntityType` constants are not available for these test lookups. Resolve entity types from the registry using official identifiers:

```java
EntityType<?> lightning = BuiltInRegistries.ENTITY_TYPE
    .getValue(Identifier.parse("minecraft:lightning_bolt"));
```

## Bed sleeping API

`ServerPlayer#startSleepInBed` receives the bed block, state, rule, and position. The Sleeping Bag supplies a virtual white bed without placing a world block:

```java
BlockState bedState = Blocks.BED.pick(DyeColor.WHITE).defaultBlockState();
AbstractBedBlock bed = (AbstractBedBlock) bedState.getBlock();
player.startSleepInBed(bed, bedState, bed.getBedRule(level, pos), pos);
```
