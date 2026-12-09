# Changelog

## v0.3.0-beta.1+fabric.26.3
### Minecraft 26.3 / Fabric Port
- Ported the complete feature set to Minecraft `26.3` with Java `25`, Fabric Loader `0.20.1`, Fabric API `0.169.0+26.3`, Loom `1.19.7`, and Gradle `9.8.2`.
- Preserved feature packages and flags, registry-safe registration, server-side Grave backups and `/ob_inventory`, MIT licensing with OpenMods Team attribution, and the `c:experience` economy (`1 XP = 20 mB = 1,620 droplets`).
- Migrated DataGen tag entries to registry keys and recipe generation to bootstrap contexts; updated loot providers, color collections, deferred rendering, entity lookups, and Sleeping Bag calls for the 26.3 API.
- Kept Trinkets Updated, JEI, and Jade as compile-only optional integrations. Runtime smoke checks used no optional mods.
- Regenerated 373 DataGen files; verified 69 mod texture references resolve with no missing PNGs. No bundled `.ogg`, common-source client imports, TODO markers, OpenGL stencil calls, or persistent VBO references.

### Verification
- `compileJava`, `compileClientJava`, `test`, `runDatagen`, `compileGametestJava`, `runGameTest`, dedicated `runServer --args="--nogui"`, and `build` pass with JDK `25.0.5.1`.
- All 32 JUnit tests and all 36 Fabric GameTests pass. Dedicated server reaches `Done (1.787s)!` and shuts down cleanly with `stop`.
- Built `build/libs/openblocks-fabric-0.3.0-beta.1+fabric.26.3.jar` (760,873 bytes); sources JAR: `openblocks-fabric-0.3.0-beta.1+fabric.26.3-sources.jar` (487,923 bytes).

## v0.2.0-beta.1+fabric.26.1.2
### Minecraft 26.1.2 / Fabric Port
- Ported the complete feature set from the completed Fabric 1.21.1 baseline to Minecraft 26.1.2 using Java 25, Fabric Loader `0.20.1`, Fabric API `0.155.4+26.1.2`, Loom `1.18.2`, and Gradle `9.9.3`.
- Migrated core, registry, networking, persistence, DataGen, and client rendering code to the 26.1.2 APIs; retained feature packages, feature flags, MIT licensing, and OpenMods Team attribution without OpenModsLib.
- Ported 16-color Elevators, Sponge, Fan, Bear Trap, Liquid XP, Tank, Vacuum Hopper, XP Drain/Shower, XP Bottler, Auto Anvil, and Auto Enchantment Table. Preserved the `c:experience` tag and `1 XP = 20 mB = 1,620 droplets` accounting.
- Ported Grave with server-side inventory backups and `/ob_inventory`, Hang Glider, Luggage, Sleeping Bag, Dev Null, Building Guides, Canvas and painting tools, Sky Blocks, 12-mob Trophy, automation blocks, utilities, and gadgets.
- Updated Building Guide rendering to the deferred render-state API and removed persistent `VertexBuffer` ownership; Sky Blocks do not use OpenGL stencil calls.
- Added GameTest coverage for migrated behavior and delayed mechanics; added English and Russian translations for item tags.
- Kept Trinkets, JEI, and Jade as optional compile-only integrations.

### Verification
- `compileJava`, `compileClientJava`, `test`, `runDatagen`, `runGameTest`, dedicated `runServer --args="--nogui"`, and `build` pass on Java `25.0.5.1`.
- All 32 JUnit tests and 36 required Fabric GameTests pass. The dedicated server reaches `Done`, stops cleanly, and loads without the optional integrations.
- Audited 64 model JSON files and 69 mod texture references: no missing PNGs. No bundled `.ogg` files, client imports in common code, or forbidden source markers were found.
- Built `build/libs/openblocks-fabric-0.2.0-beta.1+fabric.26.1.2.jar` (765,954 bytes).

## v0.1.0-beta.1+fabric.1.21.1
### Deep Acceptance Audit & Release Prep
- Bumped `mod_version` to `0.1.0-beta.1+fabric.1.21.1` in `gradle.properties`.
- Hardened `PaintMixerMixPayload` and `AutoEnchantmentSelectPayload` with `serverLevel().isLoaded(pos)` validation.
- Added `AcceptanceGameTests` (7 cross-stage integration & negative security tests), bringing the Fabric GameTest suite to 35 tests.
- Passed Dedicated Server smoke-test (`.\\gradlew.bat runServer --args="--nogui"` -> `Done (0.801s)!` and clean `stop` exit `0`).
- Updated `README.md`, `CHANGELOG.md`, `docs/DECISIONS.md` (`ADR-013`), and `docs/STATUS.md`.

### Stage 5 — Final Features, Compat & Automation
- Added Liquid XP machines: **XP Bottler**, **Auto Anvil**, and **Auto Enchantment Table** using Fabric Transfer API (`SingleFluidStorage` / `InventoryStorage`, strict droplets accounting where `1 XP = 20 mB = 1,620 droplets`), menus, screens, and server-validated payloads.
- Added automation & utility blocks: **Sprinkler**, **Block Breaker**, **Block Placer**, **Item Cannon** + **Pointer** (`BallisticsMath`), **Big Button**, **Target**, **Path**, **Rope Ladder**, **Slimalizer**, and Creative-only **Heal Block**.
- Added gadgets & entities: **Golden Egg** & **Mini-Me** (`MiniMeEntity`), **Cursor**, **Sonic Glasses**, **Cartographer** & **Map Projector**.
- Added optional `modCompileOnly` integrations for **Trinkets**, **JEI**, and **Jade** registered via optional entrypoints in `fabric.mod.json`.

### Stages 0–4
- Clean-room Fabric 1.21.1 foundation (`splitEnvironmentSourceSets()`, `OpenBlocksConfig` + `FeatureEnabledResourceCondition`, `XpUtils` droplets math, Fabric DataGen, JUnit 5, Fabric GameTest), Elevator, Sponge, Fan, Bear Trap, Liquid XP (`c:experience`), Tank, Vacuum Hopper, XP Drain/Shower, Grave + `/ob_inventory`, Hang Glider, Luggage, Sleeping Bag (`EntitySleepEvents`), `/dev/null`, Building Guide (VBO-cached), Paint/Canvas (`ForwardingBakedModel` + `ColorProviderRegistry`), Sky Blocks (`RenderType.endPortal()`), and Mob Trophies.
