# Architecture Decision Records (ADR) — OpenBlocks Modern

## ADR-001: Clean-Room Rewrite Without OpenModsLib
- **Status:** Accepted
- **Context:** Original OpenBlocks (1.12.2) depended heavily on `OpenModsLib` for reflection-based `@Sync` networking, annotation-driven block/item registration, ASM transformers, and custom config wiring.
- **Decision:** Do **not** port `OpenModsLib`. Reimplement every feature cleanly using native NeoForge 1.21.1 APIs: `DeferredRegister`, `DataComponentType<T>` (immutable `record`s with `Codec` and `StreamCodec`), `RegisterCapabilitiesEvent`, `CustomPacketPayload` via `RegisterPayloadHandlersEvent`, and `ModConfigSpec`.
- **Consequences:** Zero reflection overhead, full compatibility with NeoForge 1.21.1 dedicated servers and modern tooling, simpler onboarding and debugging.

## ADR-002: Feature-Based Package Structure (`com.openblocks.feature.<name>`)
- **Status:** Accepted
- **Context:** Putting all blocks, items, tile entities, and GUI classes into flat global packages makes a 30+ feature mod hard to navigate and test.
- **Decision:** Keep shared infrastructure in `com.openblocks.core.*` (registries, networking bus, `XpUtils`, conditions, client setup), optional mod integrations in `com.openblocks.compat.*`, DataGen in `com.openblocks.datagen.*`, and place each gameplay module in `com.openblocks.feature.<name>.*`.
- **Consequences:** Clear ownership boundaries per feature, easy dist-safety auditing, and clean incremental delivery across Stages 1–4.

## ADR-003: Feature Flags Preserve Registry Entries
- **Status:** Accepted
- **Context:** Disabling a feature by skipping `DeferredRegister` entries breaks existing worlds (missing block/item IDs on load) and invalidates DataGen outputs.
- **Decision:** Every feature flag in `Config.java` defaults to `true`. Disabling a flag **never** prevents registration in `DeferredRegister`. Instead, it disables:
  1. Crafting recipes via `FeatureEnabledCondition` (`openblocks:feature_enabled`, implementing NeoForge's `ICondition` with `MapCodec`).
  2. Creative tab visibility.
  3. Runtime event/interaction handlers.
- **Consequences:** Worlds remain safe to load and reload across config changes while allowing pack makers to cleanly disable any feature.

## ADR-004: Liquid XP Economy (`1 XP = 20 mB`, Tag `c:experience`)
- **Status:** Accepted
- **Context:** Interoperability across Minecraft 1.21.1 tech/magic mods (Create, Mob Grinding Utils, etc.) relies on a shared liquid experience convention.
- **Decision:** Standardize Liquid XP conversion at strictly **`1 XP = 20 mB`** (`XpUtils.XP_TO_MB_RATIO = 20`). Use Common Tag `c:experience` (`FluidTags`) instead of legacy `forge:experience`. All level <-> XP <-> mB conversions must go through `XpUtils`, verified by unit tests against vanilla `Player#getXpNeededForNextLevel`.
- **Consequences:** Exact lossless round-trip math with zero XP duplication or loss, plus seamless fluid compatibility with other mods.

## ADR-005: Elevator as 16 Dye-Colored Blocks Under `openblocks:elevators`
- **Status:** Accepted
- **Context:** In 1.12.2, OpenBlocks used metadata/damage values (`0..15`) for colored elevators. Metadata flattening in 1.13+ removed numeric block variants.
- **Decision:** Register 16 distinct elevator blocks (one per `DyeColor`), unified via the block/item tag `openblocks:elevators` (mirroring vanilla wool). Client jump/sneak detection sends a `CustomPacketPayload` to the server; the server validates standing position, searches along Y, checks 2 blocks of headroom, consumes configured XP, and executes the teleport.
- **Consequences:** Idiomatic 1.21.1 block model, clean DataGen for all 16 colors, and strict server-authoritative teleportation.

## ADR-006: Graves Safety, Backups, and Recovery Command
- **Status:** Accepted
- **Context:** Death-chest/grave mechanics are high-risk for item loss, dupes, and mod conflicts.
- **Decision:**
  - Subscribe to `LivingDropsEvent` at `EventPriority.LOWEST` so other mods finish modifying drops first.
  - Respect `GameRules.RULE_KEEPINVENTORY` (do not spawn a grave if enabled).
  - Handle void deaths (`y < level.getMinBuildHeight()`) and never overwrite indestructible blocks (bedrock, End portals) or existing `BlockEntity` blocks.
  - Always persist a server-side NBT inventory backup under `world/data/openblocks_backups/<uuid>_<timestamp>.nbt` and provide `/ob_inventory restore` for admins.
- **Consequences:** Guaranteed inventory safety even in modded edge cases and void deaths.

## ADR-007: Temporary Vanilla SoundEvents & Stage 1 Balance Defaults
- **Status:** Accepted (Temporary for Stage 1)
- **Context:** Per `docs/ASSET_AUDIT.md`, all 28 original `.ogg` files in `_reference/OpenBlocks-1.12.2` require provenance / CC-BY verification or clean-room replacement before shipping.
- **Decision:** For Stage 1 MVP, bind feature audio directly to vanilla `SoundEvents` (`ENDERMAN_TELEPORT` for Elevator, `SPONGE_ABSORB` / `FIRE_EXTINGUISH` for Sponge, `IRON_TRAPDOOR_CLOSE` / `IRON_TRAPDOOR_OPEN` for Bear Trap). Balance defaults match 1.12.2 (`elevatorMaxSearchDistance = 20`, `elevatorMaxPassThroughBlocks = 4`, `spongeRadius = 3`, `spongeStickRadius = 3`, `fanMaxRange = 10.0`, `fanForce = 0.05`, `bearTrapDamage = 2.0`), with `elevatorXpDrain` defaulting to `0` and `elevatorRequireSameColor = true`.
- **Consequences:** Zero unlicensed `.ogg` assets enter the repository while preserving full audio feedback; custom `ModSounds` entries can be swapped in seamlessly once audio assets are cleared.

## ADR-008: Tank Persistence, Equalization Throttling, and `c:experience` Compatibility
- **Status:** Accepted
- **Context:** Stage 2 introduces Liquid XP, portable Tanks, Vacuum Hopper, XP Drain, and XP Shower. Unthrottled multiblock tank syncing/equalizing degrades TPS, and `CompoundTag` on `ItemStack` is forbidden in 1.21.1.
- **Decision:**
  - Persist fluid inside `TankBlockItem` using NeoForge's built-in `SimpleFluidContent` via `ModDataComponents.FLUID_CONTENT` and `CopyComponentsFunction` in loot tables; omit the component when empty so empty tanks stack normally.
  - Throttle `TankBlockEntity` equalization to `tankEqualizeInterval` (default `4` ticks, staggered by block position hash) gated by `needsEqualize`, and throttle client sync packets by `tankSyncThresholdMb` (default `50` mB) unless fluid type or empty/full state changes.
  - Throttle `VacuumHopperBlockEntity` entity scans to `vacuumHopperScanInterval` (default `3` ticks) and `XpShowerBlockEntity` orb spawning to `xpShowerInterval` (default `3` ticks, draining up to `100` mB/cycle). Implement `XpDrainBlock` without any `BlockEntity` or `BlockEntityTicker` via `Block#entityInside`.
  - Use the common fluid tag `c:experience` in `XpShowerBlockEntity` and `VacuumHopperBlockEntity` for cross-mod Liquid XP interoperability.
- **Consequences:** High TPS performance for large tank walls, clean Sodium/Iris-compatible BER rendering, full `DataComponentType` stackability, and mod-agnostic XP fluid support.

## ADR-009: Stage 3 Zero-Mixin Mechanics, Grave Backups, and Glider/Luggage Persistence
- **Status:** Accepted
- **Context:** Stage 3 adds Grave, Hang Glider, Luggage, Sleeping Bag, and Dev Null. Minimizing Mixins and eliminating `CompoundTag` on `ItemStack` avoids fragile ASM patches and item sync bugs.
- **Decision:**
  - **Sleeping Bag (Zero Mixin):** Implemented purely via NeoForge native events: `PlayerSetSpawnEvent` (canceled when `ModAttachments.SLEEPING_IN_BAG` is true so existing bed respawn is untouched), `CanContinueSleepingEvent`, and `PlayerWakeUpEvent`.
  - **Grave Backups & Curios Hook:** `GraveEventHandler` listens at `EventPriority.LOWEST`, writes compressed NBT snapshots (`world/data/openblocks_backups/<uuid>_<timestamp>.nbt` via `NbtIo.writeCompressed`) with per-player rotation (`maxBackupsPerPlayer = 10`), respects `keepInventory`, never overwrites indestructible blocks or existing `BlockEntity` blocks, and exposes `IGraveExtraInventoryProvider` for future `compat/curios/` integration.
  - **Hang Glider Sync:** Uses `ModAttachments.GLIDER_DEPLOYED` synchronized via `GliderSyncPayload` (`PacketDistributor.sendToPlayersTrackingEntityAndSelf`) with identical deterministic gliding physics on client and server.
  - **Luggage & Dev Null:** Store inventories and state strictly inside immutable `record` DataComponents (`LuggageData`, `DevNullData`) backed by `ItemContainerContents`.
- **Consequences:** Zero Mixins required for Stage 3, full Dedicated Server compatibility, and safe item/death recovery.

## ADR-010: Building Guide VBO Ownership
- **Status:** Accepted
- **Context:** Building Guide shape previews need GPU-side cached geometry, while stale native buffers can leak VRAM after a settings change or chunk/world unload.
- **Decision:** `GuideVboManager` owns `VertexBuffer`s keyed by dimension and position. It rebuilds only when the geometry version changes and closes buffers on rebuild, `GuideBlockEntity#setRemoved()`, `onChunkUnloaded()`, and client `LevelEvent.Unload`.
- **Consequences:** Guide previews avoid per-frame mesh uploads and release native memory at every lifecycle boundary.

## ADR-011: Canvas Face Colors Through Baked Model Data
- **Status:** Accepted
- **Context:** Canvas stores six independent face colors, but block tint handlers alone cannot select a different color for every face.
- **Decision:** `CanvasBlockEntity` exposes a copied `int[6]` via `ModelProperty<int[]>`; `CanvasBakedModel` implements `IDynamicBakedModel` and assigns a face tint index. Paint and clean operations call `requestModelDataUpdate()` and `level.sendBlockUpdated(...)`; a block color handler resolves the matching face color.
- **Consequences:** Chunk meshes rebuild with the correct face colors without a per-frame BER or mutable model-data array sharing.

## ADR-012: Sky Blocks Use the Built-In Portal Render Type
- **Status:** Accepted
- **Context:** Sky Blocks need animated portal faces and must render without relying on GL stencil state that conflicts with Sodium and Iris.
- **Decision:** A static `SkyBlockEntity` has no ticker; its client renderer draws exposed faces through `MultiBufferSource` and `RenderType.endPortal()`. The inverted variant follows the original powered XOR inverted activation rule.
- **Consequences:** Portal rendering stays on Minecraft's supported render pipeline and uses no legacy OpenGL stencil buffer.

## ADR-013: Trophy Entity Cache and Failure Isolation
- **Status:** Accepted
- **Context:** Trophy models may represent vanilla or third-party entity types, and creating an entity each frame or allowing one broken renderer to escape can cause severe client issues.
- **Decision:** `TrophyBlockEntityRenderer` caches one client entity per entity-type ID and clears the cache on client level unload. Entity creation and rendering are protected by `try-catch (Throwable)`; the selected ID is stored in immutable `TrophyData` and copied to block drops.
- **Consequences:** Trophy types persist through placement and drops, and incompatible entity renderers do not take down the client.

## ADR-011: Stage 5 Soft Compat, Clean-Room Sounds, and Server Safety
- **Context:** Stage 5 introduces Curios/JEI/Jade integrations, 28 legacy `.ogg` sound references, and remote/redstone automation blocks (`Cursor`, `BlockBreaker`, `BlockPlacer`).
- **Decision:**
  1. Declare Curios, JEI, and Jade strictly as `compileOnly` dependencies in `build.gradle` and isolate all integration code behind `ModList.get().isLoaded(...)` in `com.openblocks.compat.*`.
  2. Omit all 28 unverified `.ogg` sound files from `src/main/resources/` and map gameplay sounds to native vanilla `SoundEvents` (documented in `docs/ASSET_AUDIT.md`).
  3. Enforce `level.isLoaded(...)` and `Config.CURSOR_MAX_DISTANCE` in `CursorItem`, rising-edge redstone triggers (`!wasPowered && powered`) and `destroySpeed >= 0` checks in `BlockBreakerBlock`/`BlockPlacerBlock`, and immutable `DataComponentType` records for `CannonTargetData`, `CursorTargetData`, and `HeightMapData`.
- **Consequences:** The mod launches cleanly in environments without optional compat mods, emits zero missing-sound warnings, and carries zero unverified third-party audio assets.

## ADR-012: Final Acceptance Audit Hardening (`v0.1.0-beta.1`)
- **Context:** Final acceptance inspection across all 8 risk zones checked packet handlers, DataComponents, texture completeness, optional dependency metadata, and real dedicated server lifecycle.
- **Decision:** Added missing `Config.isFeatureEnabled(...)` guards to `VacuumHopperSidePayload` and `ElevatorTeleportPayload`, added `level.isLoaded(pos)` check to `GuideConfigPayload`, declared optional `curios`/`jei`/`jade` dependencies in `neoforge.mods.toml`, bumped `gradle.properties` to `0.1.0-beta.1`, and expanded GameTest coverage via `AcceptanceGameTests` (32 total GameTests).
- **Consequences:** All 7 menu screens, all multi-block BlockEntities, all 64 model textures, Dedicated Server startup/shutdown (`runServer`), and negative/security invariants are verified for release `v0.1.0-beta.1`.
## ADR-013: Port Baseline to Minecraft 26.1.2 and Java 25

- Status: Accepted
- Context: The completed NeoForge 1.21.1 implementation is the migration source. The requested _reference/neoforge-1.21.1 checkout is not present; the matching source and documentation are available at Git commit b0f7ccc. Minecraft 26.1.2 updates the development runtime to Java 25 and requires a fresh audit of the game and loader APIs.
- Decision: Create branch `mc/26.1.2` from `b0f7ccc`. Use Minecraft 26.1.2, NeoForge 26.1.2.130, ModDevGradle 2.0.149, Gradle 9.2.1, official Mojang names, and Java 25. Retain feature packages, feature flags, MIT licensing, OpenMods Team attribution, 1 XP = 20 mB, `c:experience`, server-side grave backups, and optional Curios/JEI/Jade integrations as `compileOnly` dependencies. Verify migrated signatures against the resolved artifacts and keep the cheatsheet aligned with successful compilation.
- Consequences: The 26.1.2 branch compiles, its JUnit suite and 33 mod GameTests pass, DataGen and the full build succeed, and the packaged jar is available for client testing. The requested NeoForge 1.21.1 reference directory was absent, so migration was checked against the Git baseline `b0f7ccc` and the remaining read-only 1.12.2 reference.

## ADR-014: Registry-Based GameTests and 26.1 DataGen/Rendering

- Status: Accepted
- Context: Minecraft 26.1.2 replaces legacy annotation/function-driven GameTest registration and the 1.21 model/render APIs. The prior test-function loader runs before mod construction, and persistent `VertexBuffer` use is not part of the new render path.
- Decision: Register `GameTestInstance` values from NeoForge's `RegisterGameTestsEvent`, using direct server-side callbacks. Put model/language generation and client render hooks in `/client/` packages guarded by `Dist.CLIENT`. Retain the audited baseline block/item model definitions as DataGen input under `src/main/model_specs/`, emit them through the vanilla 26.1 `ModelProvider` pipeline, and submit Building Guide geometry through deferred render-state collection rather than retaining a `VertexBuffer`.
- Consequences: GameTests execute after registry loading and cover invalid remote Guide payloads; common/server source imports no client API outside `/client/` paths; all 109 generated model definitions resolve OpenBlocks texture references; no source retains a `VertexBuffer`.

## ADR-015: Minecraft 26.3 / NeoForge API Acceptance

- Status: Accepted
- Context: Minecraft 26.3 is the release target for `v0.3.0-beta.1+neoforge.26.3`. It requires Java 25 and changes several 26.1.2-era APIs while the migration must retain feature packages, flags, XP economy, grave backups, and MIT attribution.
- Decision:
  - Pin Minecraft 26.3, NeoForge 26.3.0.119 (loader 12.0.17), ModDevGradle 2.0.149, Gradle 9.2.1, and Java 25. Keep the matching NeoForge and Minecraft metadata ranges narrow to 26.3.
  - Use NeoForge transactional `ResourceHandler` / `ItemStacksResourceHandler`, `ItemAccess`, and explicit `Transaction` commits for item/fluid capabilities. Gate each exposed feature capability. Reject insertion into machine output slots while allowing server-owned machine writes.
  - Use `GatherDataRegistryEntriesEvent` and registry `BootstrapContext` for recipes/loot, `ContextIntProviders` for loot roll counts, `Tags.BlockItems` instead of the 26.3-deprecated `Tags.Items` block/item tag fields, and Minecraft's `ColorCollection` for dyed registries.
  - Keep client rendering on deferred submission. Building Guide owns no persistent `VertexBuffer`; Sky Blocks use `RenderType.endPortal()` without stencil/OpenGL calls.
  - Require an explicitly matching `GuideConfigMenuAccess` for Guide configuration packets. No Guide configuration menu currently exists, so generic open menus fail closed; existing Guide interaction remains server-side.
  - Keep Curios 17.0.2+26.3, JEI 31.25.0.136, and Jade 26.3.5 as `compileOnly` APIs guarded by `ModList`. API resolution and launch without those mods are verified; plugin behavior with each optional mod installed is not.
- Consequences: `compileJava`, JUnit, DataGen, 35 GameTests, dedicated-server startup/stop, and the release build pass on the pinned stack. The complete versioned evidence is recorded in `docs/ACCEPTANCE_26_3.md`.
