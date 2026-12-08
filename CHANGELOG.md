# Changelog

## v0.1.0-beta.1+fabric.1.21.1
### Deep Acceptance Audit & Release Prep
- Bumped `mod_version` to `0.1.0-beta.1+fabric.1.21.1` in `gradle.properties`.
- Hardened `PaintMixerMixPayload` and `AutoEnchantmentSelectPayload` with `serverLevel().isLoaded(pos)` validation.
- Added `AcceptanceGameTests` (7 cross-stage integration & negative security tests), bringing the Fabric GameTest suite to 35 tests.
- Passed Dedicated Server smoke-test (`.\gradlew.bat runServer --args="--nogui"` -> `Done (0.801s)!` and clean `stop` exit `0`).
- Updated `README.md`, `CHANGELOG.md`, `docs/DECISIONS.md` (`ADR-013`), and `docs/STATUS.md`.

### Stage 5 — Final Features, Compat & Automation
- Added Liquid XP machines: **XP Bottler**, **Auto Anvil**, and **Auto Enchantment Table** using Fabric Transfer API (`SingleFluidStorage` / `InventoryStorage`, strict droplets accounting where `1 XP = 20 mB = 1,620 droplets`), menus, screens, and server-validated payloads.
- Added automation & utility blocks: **Sprinkler**, **Block Breaker**, **Block Placer**, **Item Cannon** + **Pointer** (`BallisticsMath`), **Big Button**, **Target**, **Path**, **Rope Ladder**, **Slimalizer**, and Creative-only **Heal Block**.
- Added gadgets & entities: **Golden Egg** & **Mini-Me** (`MiniMeEntity`), **Cursor**, **Sonic Glasses**, **Cartographer** & **Map Projector**.
- Added optional `modCompileOnly` integrations for **Trinkets**, **JEI**, and **Jade** registered via optional entrypoints in `fabric.mod.json`.

### Stages 0–4
- Clean-room Fabric 1.21.1 foundation (`splitEnvironmentSourceSets()`, `OpenBlocksConfig` + `FeatureEnabledResourceCondition`, `XpUtils` droplets math, Fabric DataGen, JUnit 5, Fabric GameTest), Elevator, Sponge, Fan, Bear Trap, Liquid XP (`c:experience`), Tank, Vacuum Hopper, XP Drain/Shower, Grave + `/ob_inventory`, Hang Glider, Luggage, Sleeping Bag (`EntitySleepEvents`), `/dev/null`, Building Guide (VBO-cached), Paint/Canvas (`ForwardingBakedModel` + `ColorProviderRegistry`), Sky Blocks (`RenderType.endPortal()`), and Mob Trophies.
