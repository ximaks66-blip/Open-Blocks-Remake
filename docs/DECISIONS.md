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
