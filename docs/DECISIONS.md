# Architecture Decision Records (ADR) — OpenBlocks Modern (Fabric 26.3)

> ADR-001..013 document the completed Fabric 1.21.1 migration source. ADR-014..016 document the accepted Fabric 26.1.2 port. The active target is Minecraft 26.3 / Fabric / Java 25; current port decisions are recorded below.

## ADR-001: Mojang Mappings + Parchment (No Yarn)
- **Status:** Accepted
- **Context:** The reference NeoForge 1.21.1 implementation (`v0.1.0-beta.1`) uses Official Mojang Mappings + Parchment (`2024.11.17`). Switching to Yarn would force renaming every Minecraft symbol, increase porting friction, and raise mismatch risk.
- **Decision:** Configure `loom.layered() { officialMojangMappings(); parchment("org.parchmentmc.data:parchment-1.21.1:2024.11.17@zip") }` in `build.gradle`. All code strictly uses MojMap + Parchment identifiers.
- **Consequences:** Direct 1:1 domain logic parity with the NeoForge reference while keeping full Fabric ecosystem compatibility.

## ADR-002: Compile-Time Dist Safety via `splitEnvironmentSourceSets()`
- **Status:** Accepted
- **Context:** Dedicated server crashes from accidental client-class references are a top failure mode in Minecraft mods.
- **Decision:** Enable `loom.splitEnvironmentSourceSets()`. Common/server code lives in `src/main/java/`, while all client rendering, screens, keybinds, and client-aware DataGen providers (`FabricModelProvider`, etc.) live in `src/client/java/`.
- **Consequences:** Importing `net.minecraft.client.*` in `src/main/java/` fails at compile time (`compileJava`), providing hardware-enforced Dist Safety.

## ADR-003: Standalone Fabric Port (No MultiLoader)
- **Status:** Accepted
- **Context:** Maintaining a MultiLoader abstraction layer (`common` + `neoforge` + `fabric`) adds service-loader boilerplate and slows iteration across fluid transfer, attachments, and rendering APIs.
- **Decision:** Develop the Fabric 1.21.1 port on a dedicated branch (`feat/fabric-*`) using native Fabric API idioms directly, treating the NeoForge `v0.1.0-beta.1` port as a behavioral specification.
- **Consequences:** Simpler build, idiomatic Fabric Transfer API & networking code, and faster feature delivery.

## ADR-004: Liquid XP in Fabric Droplets (`1 XP = 1,620 droplets`)
- **Status:** Accepted
- **Context:** Fabric Transfer API represents fluid volumes in droplets where `1 Bucket = 81,000 droplets` (`FluidConstants.BUCKET`), whereas NeoForge/Forge uses `1 Bucket = 1,000 mB` (`1 XP = 20 mB`).
- **Decision:** Standardize internal Liquid XP volumes in **droplets (`long`)**:
  - `1 mB = 81 droplets` (`FluidConstants.BUCKET / 1000L`)
  - `1 XP = 20 mB = 1,620 droplets` (`FluidConstants.BUCKET / 50L`)
  - Use Common Tag `c:experience` (`TagKey<Fluid>`).
  - Store and transfer fluids strictly in droplets; convert to `mB` only for GUI/Jade display via `XpUtils.dropletsToMb(long)`.
- **Consequences:** Exact integer arithmetic with zero rounding drift across buckets, bottles, tanks, and cross-mod Fabric pipes.

## ADR-005: Zero-Dependency Gson Config + `FeatureEnabledResourceCondition`
- **Status:** Accepted
- **Context:** Adding external config libraries (e.g., Cloth Config, NightConfig) adds unnecessary dependencies and runtime surface.
- **Decision:** Persist configuration in `config/openblocks.json` using Minecraft's bundled `Gson` (`OpenBlocksConfig`). Register `FeatureEnabledResourceCondition` (`openblocks:feature_enabled`) via Fabric's `ResourceConditions.register(...)`. Disabling a feature flag never skips `Registry.register(...)`; it suppresses recipes, creative tab entries, and gameplay handlers.
- **Consequences:** Zero extra mod dependencies, safe world loading across config changes, and clean DataGen condition support.

## ADR-006: `compat/` Strategy (`compileOnly` Trinkets, JEI, Jade)
- **Status:** Accepted
- **Context:** Optional integrations (Trinkets for Glider/Sonic Glasses/Grave, JEI for recipe/info categories, Jade for WTHIT/Jade block tooltips) must never become hard runtime dependencies.
- **Decision:** Declare Trinkets, JEI, and Jade strictly as `compileOnly` in `build.gradle`, isolate all integration classes inside `com.openblocks.compat.*`, and guard entrypoints with `FabricLoader.getInstance().isModLoaded("<modid>")`.
- **Consequences:** Mod boots cleanly in standalone environments without optional integrations present.

## ADR-007: Minimal-Mixin Policy
- **Status:** Accepted
- **Context:** Unnecessary Mixins increase mod incompatibility and break across minor updates.
- **Decision:** Use native Fabric API events and hooks first (`UseBlockCallback`, `PlayerBlockBreakEvents`, `ServerLivingEntityEvents`, `EntitySleepEvents`, `AttachmentRegistry`, etc.). Only add a Mixin to `openblocks.mixins.json` when no Fabric API event covers the requirement (e.g., `DevNull` item pickup interception or specific `Grave`/player death hooks if needed), and document every Mixin with its rationale in this file.
- **Consequences:** Minimal bytecode surface and maximum compatibility with Sodium, Lithium, and modpacks.

## ADR-008: Stage 1 MVP Fabric API Adaptations & Vanilla SoundEvents
- **Status:** Accepted
- **Context:** Stage 1 ports the 4 MVP features (Elevator, Sponge & Sponge on a Stick, Fan, Bear Trap) from NeoForge 1.21.1 (`v0.1.0-beta.1`) onto Fabric 1.21.1 without introducing unverified `.ogg` assets or Mixins.
- **Decision:**
  - **Zero Mixins:** All 4 Stage 1 features use vanilla block/entity hooks (`entityInside`, `useWithoutItem`, `onPlace`, `neighborChanged`, `BlockEntityTicker`) plus native Fabric APIs (`PayloadTypeRegistry.playC2S()`, `ServerPlayNetworking`, `ServerPlayConnectionEvents.DISCONNECT`, `ClientTickEvents.END_CLIENT_TICK`, `ColorProviderRegistry.BLOCK/ITEM`, `FabricItemGroup`).
  - **BlockEntityType Creation:** Use MojMap `BlockEntityType.Builder.of(...).build(null)` directly (enabled by Fabric Transitive Access Wideners) instead of deprecated `FabricBlockEntityTypeBuilder`.
  - **Vanilla `SoundEvents`:** Map Stage 1 gameplay audio to vanilla `SoundEvents` (`ENDERMAN_TELEPORT` for Elevator, `SPONGE_ABSORB` / `FIRE_EXTINGUISH` for Sponge, `IRON_TRAPDOOR_CLOSE` / `IRON_TRAPDOOR_OPEN` for Bear Trap) per `docs/ASSET_AUDIT.md`.
  - **Sponge Lava Behavior:** Controlled via `spongeBurnOnLava` in `OpenBlocksConfig` (default `true`, matching NeoForge 1:1).
- **Consequences:** Full compile-time Dist Safety (`splitEnvironmentSourceSets()`), zero Mixins, zero missing/unlicensed audio files, and 1:1 behavioral parity with the NeoForge baseline.

## ADR-009: Stage 2 Droplets Economy, Transfer API Transactions & Throttled Tank Sync
- **Status:** Accepted
- **Context:** Stage 2 adds Liquid XP (`c:experience`), Tank, Vacuum Hopper, XP Drain, and XP Shower on Fabric 1.21.1. Fabric Transfer API uses droplets (`1 Bucket = 81,000 droplets`) and explicit `Transaction` / `TransactionContext` lifecycles.
- **Decision:**
  - **Strict Droplets Storage:** `TankBlockEntity`, `VacuumHopperBlockEntity`, `XpDrainBlock`, and `XpShowerBlockEntity` store and move fluids strictly in `long` droplets (`1 XP = 20 mB = 1,620 droplets`), converting to `mB` only for GUI/tooltip display (`XpUtils.dropletsToMb`).
  - **Immutable Item Persistence:** `TankData(FluidVariant variant, long amount)` is persisted via `ModDataComponents.TANK_DATA` and `CopyComponentsFunction` in loot tables, omitted when empty so empty tanks stack to `64`.
  - **Equalization & Sync Throttling:** `TankBlockEntity` uses `SingleFluidStorage` + `StorageUtil.move` with position-hashed equalization intervals (`tankEqualizeInterval`) and delta sync thresholds (`tankSyncThresholdMb`).
  - **Zero-Ticker XP Drain:** `XpDrainBlock` has no `BlockEntity` or `BlockEntityTicker`, draining standing players/orbs directly via `entityInside` into `FluidStorage.SIDED` below (`Direction.UP`).
  - **9-Slot Vacuum Hopper & `ExtendedScreenHandlerFactory`:** `VacuumHopperBlockEntity` uses a 9-slot `SimpleContainer` + `InventoryStorage` and `SingleFluidStorage`, exposes `ItemStorage.SIDED`/`FluidStorage.SIDED`, and validates `VacuumHopperSidePayload` against `OpenBlocksConfig.isFeatureEnabled("vacuum_hopper")` and distance (`<= 8` blocks).
- **Consequences:** Exact integer XP<->droplets accounting with zero rounding drift, rollback-safe Transfer API transactions, low TPS overhead on large Tank arrays, and zero Mixins.

## ADR-010: Stage 3 Two Surgical Mixins (Grave & Dev Null), Backups, Glider Tracking & Zero-Mixin Sleeping Bag
- **Status:** Accepted
- **Context:** Fabric API 1.21.1 lacks a cancellable pre-pickup `ItemEntity` event before `Player#getInventory().add(...)` and `ServerLivingEntityEvents.AFTER_DEATH` fires after `Player#dropEquipment()` has already scattered items. Meanwhile, `EntitySleepEvents` provides full native hooks for Sleeping Bag.
- **Decision:**
  - **2 Surgical `@Inject` Mixins Only (`openblocks.mixins.json`):**
    1. `PlayerDropEquipmentMixin` (`Player#dropEquipment` `@At("HEAD")`, cancellable): lets `GraveEventHandler.handlePlayerDropEquipment(ServerPlayer)` capture inventory (respecting Vanishing Curse, `RULE_KEEPINVENTORY`, `isFeatureEnabled("grave")`, `IGraveExtraInventoryProvider`, and safe non-BlockEntity/non-bedrock placement) and cancel vanilla scatter only if the Grave was successfully placed.
    2. `ItemEntityPickupMixin` (`ItemEntity#playerTouch` `@At("HEAD")`, cancellable): lets `DevNullEventHandler.handlePickup` fill matching `DevNullItem` (`DevNullData`) up to `maxStackSize` and void excess before vanilla inventory insertion.
  - **Grave Backups & Admin Commands:** `InventoryBackupManager` writes compressed NBT snapshots (`NbtIo.writeCompressed`) under `world/data/openblocks_backups/<uuid>_<timestamp>_<seq>.nbt` rotated to `graveMaxBackupsPerPlayer` (`10`), exposed via `/ob_inventory list|restore` (`CommandRegistrationCallback.EVENT`, OP >= 2).
  - **Hang Glider Sync:** Uses `ModAttachments.GLIDER_DEPLOYED` synchronized via `GliderSyncPayload` (`playS2C`) to `PlayerLookup.tracking(player)` and `EntityTrackingEvents.START_TRACKING`, with `GliderFeatureRenderer` attached via `LivingEntityFeatureRendererRegistrationCallback.EVENT`.
  - **Zero-Mixin Sleeping Bag:** Uses `ModAttachments.SLEEPING_IN_BAG` + `EntitySleepEvents` (`ALLOW_BED`, `ALLOW_SETTING_SPAWN`, `SET_BED_OCCUPATION_STATE`, `MODIFY_WAKE_UP_POSITION`, `STOP_SLEEPING`) to preserve existing bed spawn points.
  - **Luggage:** `LuggageEntity` uses `SimpleContainer(54)` (`27` active normally, `54` after `thunderHit`), `ExtendedScreenHandlerFactory<LuggageMenu.OpeningData>`, and `LuggageData` (`ItemContainerContents` + `special`).
- **Consequences:** Minimal 2-Mixin bytecode footprint, zero `@Overwrite`/`@Redirect`, guaranteed inventory safety on death/void, and clean Zero-Mixin sleep & glider sync.

## ADR-011: Stage 4 Fabric Rendering Architecture (FRAPI Canvas, Sky Blocks & VBO Lifecycle)

- **Context:** NeoForge 1.21.1 implemented `Canvas` via `IDynamicBakedModel` + `ModelData` and released Building Guide VBOs via NeoForge level/chunk hooks. Fabric 1.21.1 replaces these with FRAPI (`fabric-renderer-api-v1`) and Fabric client lifecycle events.
- **Decision:**
  1. **Canvas (`CanvasBakedModel`):** Implement `FabricBakedModel` via `ForwardingBakedModel` (`isVanillaAdapter() == false`) registered with `ModelLoadingPlugin.register(...)` (`modifyModelAfterBake`) alongside `ColorProviderRegistry.BLOCK`. `CanvasBlockEntity` implements `RenderDataBlockEntity#getRenderData()` returning a defensive copy of its 6-face RGB array, read via `BlockAndTintGetter#getBlockEntityRenderData(pos)` and emitted via `QuadEmitter`.
  2. **Sky Blocks (`SkyBlockEntityRenderer`):** Render exposed faces of active `SkyBlock` / `InvertedSkyBlock` using `RenderType.endPortal()` and `Block.shouldRenderFace(...)` with zero OpenGL Stencil Buffer usage, ensuring Sodium/Iris compatibility.
  3. **Building Guide VBOs (`GuideVboManager`):** Strictly call `VertexBuffer#close()` on geometry version rebuild, `GuideBlockEntity#setRemoved()`, `ClientChunkEvents.CHUNK_UNLOAD`, `ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE`, and `ClientPlayConnectionEvents.DISCONNECT`.
  4. **Zero New Mixins:** Stage 4 introduces no Mixins to `openblocks.mixins.json`.
- **Consequences:** Full Dist Safety (`0` client imports in `src/main/java/`), native Fabric Rendering API compatibility, and deterministic native GPU buffer cleanup.

## ADR-012: Stage 5 Soft Compat Isolation, Droplets Machines & Audio Policy (Fabric 1.21.1)

- **Context:** Stage 5 completes the remaining XP machines, automation utilities, gadgets, and optional integrations (`Trinkets`, `JEI`, `Jade`).
- **Decision:**
  1. **`modCompileOnly` Soft Compat:** Declared `dev.emi:trinkets:3.10.0`, `mezz.jei:jei-1.21.1-fabric-api:19.27.0.350`, and `maven.modrinth:jade:15.10.6+fabric` strictly as `modCompileOnly` in `build.gradle`. `CompatBootstrap` guards `TrinketsCompat` behind `FabricLoader.getInstance().isModLoaded("trinkets")`, while JEI (`jei_mod_plugin`) and Jade (`jade`) plugins are registered cleanly via optional `fabric.mod.json` entrypoints so the mod and all automated tests run in clean environments without these mods installed.
  2. **Zero-Mixin Sonic Glasses:** `GadgetsClientHandler` attaches a `SoundEventListener` via `ClientLifecycleEvents.CLIENT_STARTED -> Minecraft.getInstance().getSoundManager().addListener(...)` inside `src/client/java/`, visualizing sound origins with `ParticleTypes.NOTE` when worn in the helmet slot or Trinkets `head/hat` slot.
  3. **Droplets Transfer API:** `XpBottlerBlockEntity`, `AutoAnvilBlockEntity`, `AutoEnchantmentTableBlockEntity`, and `SprinklerBlockEntity` operate internally in droplets (`long`) using `SingleFluidStorage` and `InventoryStorage`, exposing `FluidStorage.SIDED` / `ItemStorage.SIDED` and converting to mB solely for GUI `ContainerData` and Jade display via `XpUtils.dropletsToMb(long)`.
  4. **Audio Hygiene:** Zero `.ogg` sound assets added; all feedback uses vanilla `SoundEvents`.
- **Consequences:** Runtime-optional mod compat with zero hard dependencies, zero new Mixins beyond ADR-010, and clean Fabric Transfer API compliance.

## ADR-013: Deep Acceptance Audit & v0.1.0-beta.1+fabric.1.21.1 Readiness (2026-12-08)

- **Context:** Prior to tagging `v0.1.0-beta.1+fabric.1.21.1` on `feat/fabric-stage-5-final-features-compat`, conducted a full release-gate audit covering server network payload validation, generated texture resolution, automated integration coverage across Stages 3–5, dedicated server boot (`runServer`), Dist Safety, and Mixin minimalism.
- **Decision:**
  1. **Payload Hardening:** Added `player.serverLevel().isLoaded(payload.pos())` validation alongside existing distance (`<= 64.0`) and open-menu checks on `PaintMixerMixPayload` and `AutoEnchantmentSelectPayload`.
  2. **Acceptance Integration Suite:** Added `AcceptanceGameTests` (7 `@GameTest` scenarios covering Hang Glider/Sleeping Bag lifecycle, Inverted Sky Block + Canvas paint/cleanup, Auto Anvil droplets repair, Auto Enchantment Table bookshelf scaling, Sprinkler/Item Cannon/Pointer/Button/Target/Heal Block flows, Golden Egg/Mini-Me/Cartographer/Map Projector flows, and negative security validation) for a total of 35 GameTests.
  3. **Dedicated Server Smoke-Test:** Verified `.\gradlew.bat runServer --args="--nogui"` boots cleanly (`Done (0.801s)!`) with `openblocks 0.1.0-beta.1+fabric.1.21.1`, zero mod/mixin/recipe/tag/command errors, and shuts down cleanly via `stop` (exit 0). Vanilla DFU log notices for `luggage` and `mini_me` (`No data fixer registered`) are expected for non-DFU custom mod entities and non-fatal.
  4. **Resource & Mixin Compliance:** Verified 100% texture path resolution across all generated model `.json` files, 0 client imports in `src/main/java/`, 0 `.ogg` files in `src/main/resources/`, 0 `TODO`/`FIXME`/`UnsupportedOperationException` stubs, and strictly 2 minimal `@Inject` mixins (`ItemEntityPickupMixin`, `PlayerDropEquipmentMixin`).
- **Consequences:** Release `0.1.0-beta.1+fabric.1.21.1` meets all `AGENTS.md` and Quality Gate criteria for Fabric 1.21.1.

## ADR-014: Fabric Port to Minecraft 26.1.2 and Java 25
- **Status:** Accepted
- **Context:** Continue the complete Fabric feature set on Minecraft 26.1.2 while preserving the accepted NeoForge 26.3 branch and the completed Fabric 1.21.1 branch as independent references.
- **Decision:** Work in a separate Git worktree/branch, target Minecraft `26.1.2`, Fabric Loader `0.20.1`, Fabric API `0.155.4+26.1.2`, Fabric Loom `1.18.2`, Gradle `9.9.3`, and Java `25`. Keep feature packages, configuration flags, MIT licensing/attribution, `c:experience`, and the Fabric Transfer API economy (`1 XP = 1,620 droplets`) intact.
- **Consequences:** This is a standalone Fabric artifact; no files or history on the NeoForge 26.3 branch are changed.

## ADR-015: Unobfuscated 26.1+ Toolchain and API Migration
- **Status:** Accepted
- **Context:** Minecraft 26.1+ uses unobfuscated official names and Fabric Loom no longer remaps Minecraft or mods. Fabric API 26.1 also renames client event classes, networking methods, DataGen types, and several common API entry points.
- **Decision:** Use `net.fabricmc.fabric-loom` without `mappings {}`, switch Fabric dependencies to standard Gradle configurations (`implementation` / `compileOnly`), produce the normal `jar` task artifact, and migrate symbols against the official Fabric 26.1 porting guide and locally resolved Loom sources. Do not carry over Parchment or the 1.21 remap pipeline.
- **Consequences:** Compile and runtime checks must validate the non-remapped artifact; the project cheatsheet records only APIs verified against this toolchain.

## ADR-016: 26.1.2 Runtime API, Renderer, and Test Migration (2026-12-08)
- **Status:** Accepted
- **Context:** Compile-only API updates were insufficient for the 26.1.2 port. DataGen reached mod initialization and exposed missing block/item registry ids; GameTests exposed an absent arena resource and stale time, respawn, entity, and helper APIs; server verification exposed an outdated acceptance file in the run directory.
- **Decision:**
  1. Bind `ResourceKey` ids into `BlockBehaviour.Properties` and `Item.Properties` before constructing each registry object. Keep vanilla dyes referenced through `Items.*_DYE` in generated recipes.
  2. Use `ValueInput`/`ValueOutput` for block-entity persistence. For renderer-thread data, return copied snapshots; Canvas returns a detached face-color array.
  3. Use 26.1 deferred render states and `SubmitNodeCollector` for Guide lines. Remove persistent Guide VBO ownership. Keep Sky Blocks on the engine end-portal render type without direct stencil calls.
  4. Port GameTests to typed `GameTestHelper#getBlockEntity`, `ServerPlayer.RespawnConfig`, world clock manager methods, `teleportTo`, and `EntitySpawnReason`. Store `empty_arena.nbt` under the GameTest source set and use Fabric's `maxTicks` for delayed tests.
  5. Run dedicated-server smoke tests with `run/eula.txt` set to `eula=true` only in the local test run directory; optional integrations remain absent from runtime launches.
- **Consequences:** Datagen, all 36 GameTests, and the dedicated-server startup/shutdown check pass on Java 25; current API examples are documented in `docs/FABRIC_26_1_2_CHEATSHEET.md`.

## ADR-017: Fabric Port to Minecraft 26.3 and Java 25
- **Status:** Accepted
- **Context:** Continue feature parity on Fabric 26.3 while preserving the accepted NeoForge 26.3 branch and Fabric 26.1.2 implementation.
- **Decision:** Isolate this port on `codex/mc-26.3-fabric`; use Minecraft `26.3`, Fabric Loader `0.20.1`, Fabric API `0.169.0+26.3`, Fabric Loom `1.19.7`, Gradle `9.8.2`, and Java `25`. Keep the unobfuscated official names, feature packages and flags, MIT license attribution, `c:experience`, and the Transfer API economy (`1 XP = 20 mB = 1,620 droplets`). Optional Trinkets Updated, JEI, and Jade artifacts remain `compileOnly`.
- **Consequences:** The Fabric 26.3 artifact and docs evolve independently from both accepted branches; runtime launches remain valid without optional integrations.

## ADR-018: 26.3 DataGen, Rendering, and Runtime API Changes
- **Status:** Accepted
- **Context:** The 26.3 compile and GameTest migration exposed changed tag appender generics, recipe bootstrap contexts, integer loot providers, color collection fields, render pose/collector methods, dynamic entity lookups, and sleeping-bed parameters.
- **Decision:** Resolve tag values to registry keys through `RegistryTagAppender`; construct `RecipeProvider` with recipe and advancement `BootstrapContext`s; use `Holder<ContextIntProvider>` for loot rolls; access color variants through `Items.WOOL`/`Items.DYE`; use `Minecraft.gui.screen()`, `PoseStack.rotateDegrees`, and the current ordered model submit signature. Resolve entity types through `BuiltInRegistries` and pass a virtual white bed to `ServerPlayer.startSleepInBed`.
- **Consequences:** `compileJava`, `compileClientJava`, DataGen, and the GameTest source set validate these signatures. Checked examples are in `docs/FABRIC_26_3_CHEATSHEET.md`.
