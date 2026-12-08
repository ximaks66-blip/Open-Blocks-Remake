# AGENTS.md — OpenBlocks Modern (Minecraft 1.21.1 / NeoForge)

This repository is a **clean-room rewrite** of OpenBlocks for **Minecraft 1.21.1** on **NeoForge** using **Java 21** and **ModDevGradle**.

## 1. Tech Stack & Conventions

- **Minecraft:** `1.21.1`
- **Loader:** NeoForge `21.1.x` (`21.1.268`)
- **Build System:** Gradle + `net.neoforged.moddev` (`2.0.149`) — **NEVER** use NeoGradle or ForgeGradle.
- **Mappings:** Official Mojang Mappings + ParchmentMC (`1.21.1` / `2024.11.17`).
- **Java:** `21` (prefer `record`, switch expressions, pattern matching, `sealed` where appropriate).
- **Mod ID:** `openblocks` | **Base Package:** `com.openblocks`
- **Manifest:** `src/main/templates/META-INF/neoforge.mods.toml` (processed via `generateModMetadata`).
- **Reference Spec (Read-Only):** `_reference/OpenBlocks-1.12.2/` is excluded from Git and exists **strictly as a behavioral specification** (formulas, radii, timings, sounds). **NEVER copy Java code from `_reference/` into `src/`.**

---

## 2. Hard Anti-Patterns (STRICTLY FORBIDDEN)

1. **NO OpenModsLib Porting:** Never implement reflection-based `@Sync`, custom annotation-driven registration, or ASM class transformers. Use native NeoForge 1.21.1 APIs only.
2. **NO `CompoundTag` on `ItemStack`:** Use `DataComponentType<T>` with **immutable** Java `record` types, `Codec<T>` (disk), and `StreamCodec<RegistryFriendlyByteBuf, T>` (network). Never store mutable `List`/`Map` references inside a Data Component.
3. **NO `BlockEntity#getCapability()`:** The old method is removed. Register all capabilities centrally via `RegisterCapabilitiesEvent` on the Mod Event Bus, and call `level.invalidateCapabilities(pos)` whenever block state/sided config changes.
4. **NO `SimpleChannel`:** Removed in 1.21.1. All networking must use `CustomPacketPayload` `record`s with `StreamCodec` registered in `RegisterPayloadHandlersEvent` (`ModNetworking`). Never trust client-side state (e.g., Elevator teleports must be validated and executed on the server).
5. **NO `forge:` Tags:** Use Common Tags (`c:*`, e.g., `c:experience`) instead of `forge:*`.
6. **STRICT Dist Safety:** NEVER import `net.minecraft.client.*` in shared packages (`Block`, `Item`, `BlockEntity`, `Entity`, `Menu`, `core/util`, `core/network` payload definitions, etc.). All client-only code MUST live inside `client/` packages or classes annotated with `@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)`.
7. **NO Manual JSON for Generated Assets/Data:** Never hand-write JSON for recipes, simple block/item models, loot tables, blockstates, or tags. Everything must be generated via **NeoForge DataGen** (`GatherDataEvent` in `com.openblocks.datagen`).
8. **NO Unnecessary `BlockEntityTicker`:** Do not attach a ticker to `BlockEntity` blocks that only react to events/interactions. For periodic logic (e.g., Sprinkler, Tank equalization), throttle with an explicit tick counter or block ticks.
9. **NO API Hallucination:** Before using any Minecraft/NeoForge class or method, verify its exact signature against the decompiled 1.21.1 sources in the Gradle cache or `docs/NEOFORGE_1_21_1_CHEATSHEET.md`.

---

## 3. Feature Package Architecture & Feature Flags

- Implement each gameplay feature in an isolated package: `com.openblocks.feature.<name>/`.
- **Feature Flags (`Config.java` + `FeatureEnabledCondition`):**
  - Every feature has a boolean flag in `Config.java`.
  - Disabling a feature in config MUST **NOT** skip `DeferredRegister` registration (to prevent missing-registry world corruption).
  - Instead, disabling a feature suppresses its recipe via `FeatureEnabledCondition`, hides it from the Creative Tab, and disables its gameplay/event handlers.

---

## 4. Definition of Done (Feature Development Protocol)

Every feature task must follow these steps in order:

1. **Read Specification:** Inspect the behavior, timings, formulas, and assets in `_reference/OpenBlocks-1.12.2/` and `docs/ASSET_AUDIT.md`.
2. **Check Project Memory:** Read `docs/DECISIONS.md` and `docs/STATUS.md`. Update `STATUS.md` to `In Progress`.
3. **Implement Cleanly:**
   - Write feature classes in `com.openblocks.feature.<name>/`.
   - Register objects in `core/registry/*` (or feature-scoped `DeferredRegister` wired in `OpenBlocks`).
   - Add DataGen entries (models, blockstates, recipes with `FeatureEnabledCondition`, loot tables, tags, and both `en_us` + `ru_ru` translations in `ModLangProvider`).
4. **Write Automated Tests:**
   - JUnit 5 unit tests in `src/test/java/com/openblocks/...` for pure logic/math.
   - NeoForge GameTests in `src/main/java/com/openblocks/gametest/...` for in-world mechanics.
5. **Verify (Zero-Error Gate):**
   - `.\gradlew.bat runData` (exit 0)
   - `.\gradlew.bat test` (exit 0)
   - `.\gradlew.bat build` (exit 0)
   - `.\gradlew.bat runGameTestServer` (exit 0)
   - Audit `src/main/java/` for `net.minecraft.client` imports outside `client/` packages.
6. **Report:** Update `docs/STATUS.md` (`In Review` / `Done`) and present a concise verification summary to the Technical Curator.
