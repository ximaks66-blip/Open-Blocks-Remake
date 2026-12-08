# Acceptance Report — OpenBlocks Modern 26.3

## Target and source baseline

- Branch: `mc/26.3`; source baseline: NeoForge 1.21.1 Git commit `b0f7ccc`, ported through the 26.1.2 branch state.
- Minecraft: `26.3`.
- NeoForge: `26.3.0.119`; FML loader: `12.0.17`.
- ModDevGradle: `2.0.149`; Gradle: `9.2.1`.
- Java: Eclipse Temurin `25.0.5.1+2`.
- Mod ID/version/license: `openblocks`, `0.3.0-beta.1+neoforge.26.3`, MIT; OpenMods Team authors Mikeemoo and boq retained.
- The requested `_reference/neoforge-1.21.1/` directory is absent. The historical 1.21.1 baseline is available in Git; `_reference/OpenBlocks-1.12.2/` was left read-only.

## API and defect findings

- Replaced old capability-shaped item/fluid paths with NeoForge 26.3 transactional `ResourceHandler`, `ItemStacksResourceHandler`, and `ItemAccess` operations. Updated Tank item capabilities and committed transfer transactions only on success.
- Migrated registry-entry DataGen to `GatherDataRegistryEntriesEvent` and `BootstrapContext` recipe/loot providers; loot roll counts use `ContextIntProviders`. Migrated dyed block/item access to `ColorCollection` and recipe tags to `Tags.BlockItems`.
- Removed the remaining deprecated `Tags.Items.*` and `GameTestHelper.makeMockServerPlayerInLevel()` calls; final `compileJava` reports no warnings.
- Added missing feature gates for Tank and Vacuum Hopper fluid capabilities and the Paint Mixer item capability.
- Blocked external insertion into XP Bottler and Auto Anvil output slots. XP Bottler writes completed output through its machine-owned path; the GameTest covers both output handlers.
- Replaced empty or nonfunctional `ContainerData#set` stubs with client-side menu data mirrors for progress, fluid values, costs, paint preview, and Vacuum Hopper side masks.
- Tightened Guide configuration packet validation: an unrelated open menu no longer authorizes a nearby Guide update. A packet now requires `GuideConfigMenuAccess` for the exact Guide position. No built-in Guide configuration menu implements that contract yet, so this endpoint fails closed; current Guide interactions remain server-side.

## Compatibility APIs

| Mod | Resolved API | Runtime status |
| --- | --- | --- |
| Curios | `17.0.2+26.3` | `compileOnly`, guarded by `ModList`; plugin behavior with Curios installed not exercised |
| JEI | `31.25.0.136` | common/NeoForge APIs `compileOnly`; plugin behavior with JEI installed not exercised |
| Jade | `26.3.5+neoforge` | `compileOnly`, guarded by `ModList`; plugin behavior with Jade installed not exercised |

Dedicated-server startup without these optional mods passed; the runtime mod list contained only Minecraft, NeoForge, and OpenBlocks.

## Zero-Error Gate

| Check | Result |
| --- | --- |
| `compileJava` | Exit 0; no compiler warnings |
| `test` | Exit 0; 29 JUnit tests, 0 failures, errors, or skips |
| `runData` | Exit 0 |
| JSON and texture audit | 217 asset JSON files parsed; 49 models with texture maps; 64 unique texture references; 0 missing PNG files |
| `runGameTestServer` | Exit 0; all 35 tests completed with 0 required failures |
| `runServer` smoke | Exit 0; NeoForge and OpenBlocks initialized, server printed `Done`, command `stop` issued over RCON, graceful shutdown completed |
| `build` | Exit 0; jar `build/libs/openblocks-0.3.0-beta.1+neoforge.26.3.jar`, 816,979 bytes; SHA-256 `91c7757b55327bf400395c110c3948d232bff3870e060291f88fb180d8141ed8` |
| Dist safety | 0 Minecraft/Fabric client imports outside `/client/` packages |
| Tick/render audit | Grave, Trophy, XP Drain, Guide, and Sky Blocks have no ticker; 0 `VertexBuffer`, stencil, or `org.lwjgl.opengl` references |
| Placeholder/audio audit | 0 TODO/FIXME/XXX/HACK/`UnsupportedOperationException`; 0 `.ogg` files in `src/main/resources` |
| XP/common tag | `1 XP = 20 mB`; generated `c:experience` contains both Liquid XP fluids |
| Git ignores | `build/`, `.gradle/`, `run/`, and `_reference/` are ignored |

Verification logs were written under the ignored `build/` directory during the audit (`compileJava-26.3-release.log`, `test-26.3-release.log`, `runData-26.3-release.log`, `runGameTestServer-26.3-release.log`, `runServer-26.3-release.log`, and `build-26.3-release.log`).

## Acceptance decision

The requested server-side zero-error gates pass, and the release jar is ready for client testing. The branch is ready for curator review and tag `v0.3.0-beta.1+neoforge.26.3`. A visual client pass and hands-on testing with each optional integration remain manual checks; they are not represented as completed here.
