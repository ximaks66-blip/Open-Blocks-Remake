# AGENTS.md — OpenBlocks Modern (Minecraft 26.1.2 / Fabric)

This repository branch is a **clean-room Fabric port** of OpenBlocks Modern for **Minecraft 26.1.2** using **Java 25** and **Fabric Loom** (`net.fabricmc.fabric-loom`). The completed Fabric 1.21.1 port remains the migration source; the accepted NeoForge 26.3 branch is separate and must not be modified from this worktree.

## 1. Tech Stack & Conventions

- **Minecraft:** `26.1.2`
- **Loader:** Fabric Loader `0.20.1` + Fabric API `0.155.4+26.1.2`
- **Build System:** Gradle `9.9.3` + `net.fabricmc.fabric-loom` (`1.18.2`) — **NEVER** use Yarn or ForgeGradle/NeoGradle.
- **Mappings:** Minecraft 26.1+ ships with unobfuscated official Mojang names. Do not configure Yarn, Parchment, intermediary mappings, or remapping.
- **Java:** `25` (prefer `record`, switch expressions, pattern matching, `sealed` where appropriate).
- **Mod ID:** `openblocks` | **Base Package:** `com.openblocks`
- **Manifest:** `src/main/resources/fabric.mod.json` + `src/main/resources/openblocks.mixins.json`
- **Reference Spec (Read-Only):** `_reference/OpenBlocks-1.12.2/` is excluded from Git and exists **strictly as a behavioral specification** (formulas, radii, timings, sounds). **NEVER copy Java code from `_reference/` into `src/`.**

---

## 2. Hard Anti-Patterns (STRICTLY FORBIDDEN)

1. **NO OpenModsLib Porting:** Never implement reflection-based `@Sync`, custom annotation-driven registration, or ASM class transformers. Use native Fabric 26.1.2 APIs only.
2. **NO non-official mappings:** Use the unobfuscated official Mojang class, method, and field names shipped for Minecraft 26.1.2. Do not add Yarn or a remapping layer.
3. **STRICT Dist Safety (`splitEnvironmentSourceSets()`):**
   - `loom.splitEnvironmentSourceSets()` enforces compile-time separation between `src/main/` (common/server) and `src/client/` (client + client-side DataGen).
   - **NEVER** import `net.minecraft.client.*` or `net.fabricmc.fabric.api.client.*` in `src/main/`. All client-only code MUST live in `src/client/java/`.
4. **NO `CompoundTag` on `ItemStack`:** Use `DataComponentType<T>` with **immutable** Java `record` types, `Codec<T>` (disk), and `StreamCodec<RegistryFriendlyByteBuf, T>` (network). Never store mutable `List`/`Map` references inside a Data Component.
5. **STRICT Fluid Droplets Rule (Fabric Transfer API):**
   - In Fabric Transfer API, `1 Bucket = 81,000 droplets` (`FluidConstants.BUCKET`), and `1 mB = 81 droplets`.
   - Therefore **`1 XP = 20 mB = 1,620 droplets`** (`FluidConstants.BUCKET / 50L`).
   - All internal fluid storage, tank capacities, transfers, and equalization math MUST operate strictly in **droplets (`long`)**. Convert to millibuckets (`mB`) **only** for GUI / Jade display via `XpUtils.dropletsToMb(long)`.
6. **NO Manual JSON for Generated Assets/Data:** Never hand-write JSON for recipes, simple block/item models, loot tables, blockstates, translations, or tags. Everything must be generated via **Fabric DataGen** (`src/client/java/com/openblocks/datagen/` -> `src/main/generated/`).
7. **NO `forge:` Tags:** Use Common Tags (`c:*`, e.g., `c:experience`) instead of `forge:*`.
8. **Minimal Mixin Policy:** Prefer native Fabric API events (`PlayerBlockBreakEvents`, `UseBlockCallback`, `ServerLivingEntityEvents`, `EntitySleepEvents`, `ItemEntity` / `AttachmentRegistry`, etc.). Only add a Mixin to `openblocks.mixins.json` when Fabric API 26.1.2 lacks a native hook, and **always record the justification in `docs/DECISIONS.md`**.
9. **Server-Authoritative Networking:** Use `PayloadTypeRegistry` + `CustomPacketPayload` `record`s with `StreamCodec` and `ServerPlayNetworking` / `ClientPlayNetworking`. Never trust client-side state.
10. **NO API Hallucination:** Before using any Minecraft/Fabric API class or method, verify its exact signature against the Loom sources or `docs/FABRIC_26_1_2_CHEATSHEET.md`.

---

## 3. Feature Package Architecture & Feature Flags

- Implement each gameplay feature in an isolated package:
  - Common/server logic: `src/main/java/com/openblocks/feature/<name>/`
  - Client renderers/screens/keybinds: `src/client/java/com/openblocks/client/feature/<name>/`
- **Feature Flags (`OpenBlocksConfig` + `FeatureEnabledResourceCondition`):**
  - Every feature has a boolean flag in `OpenBlocksConfig` (`config/openblocks.json` via Gson).
  - Disabling a feature in config MUST **NOT** skip `Registry.register(...)` (to prevent missing-registry world corruption).
  - Instead, disabling a feature suppresses its recipe via `FeatureEnabledResourceCondition` (`openblocks:feature_enabled`), hides it from Creative Tabs, and disables its gameplay/event handlers.

---

## 4. Definition of Done (Feature Development Protocol)

Every feature task must follow these steps in order:

1. **Read Specification:** Inspect the behavior, timings, formulas, and assets against the completed Fabric 1.21.1 port, `_reference/OpenBlocks-1.12.2/`, and `docs/ASSET_AUDIT.md`.
2. **Check Project Memory:** Read `docs/DECISIONS.md` and `docs/STATUS.md`. Update `docs/STATUS.md` to `In Progress`.
3. **Implement Cleanly:**
   - Write common feature classes in `src/main/java/com/openblocks/feature.<name>/` and client classes in `src/client/java/com/openblocks/client/feature.<name>/`.
   - Register objects in `core/registry/*`.
   - Add DataGen entries in `src/client/java/com/openblocks/datagen/` (models, blockstates, recipes with `FeatureEnabledResourceCondition`, loot tables, tags, and both `en_us` + `ru_ru` translations).
4. **Write Automated Tests:**
   - JUnit 5 unit tests in `src/test/java/com/openblocks/...` for pure logic/math.
   - Fabric GameTests in `src/gametest/java/com/openblocks/gametest/...` for in-world mechanics. Use the Fabric annotation's `maxTicks` for delayed scenarios.
5. **Verify (Zero-Error Gate):**
   - `.\gradlew.bat compileJava compileClientJava` (exit 0; use Java 25)
   - `.\gradlew.bat test` (exit 0)
   - `.\gradlew.bat runDatagen` (exit 0)
   - `.\gradlew.bat runGameTest` (exit 0)
   - `.\gradlew.bat build` (exit 0)
   - Audit `src/main/java/` for `net.minecraft.client` imports (must be 0).
6. **Report:** Update `docs/STATUS.md` (`Done`) and present a concise verification summary.
