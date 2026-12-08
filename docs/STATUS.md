# Project Status — OpenBlocks Modern (Minecraft 26.3 / NeoForge)

> Target stack: Minecraft 26.3, NeoForge 26.3.0.119, FML 12.0.17, ModDevGradle 2.0.149, Gradle 9.2.1, Temurin Java 25.0.5.1+2.
> Branch: `mc/26.3`; baseline commit `b0f7ccc`. The current acceptance changes are recorded in `docs/ACCEPTANCE_26_3.md`.
> Reference: `_reference/neoforge-1.21.1/` is not present. The 1.21.1 implementation is available from the Git baseline; `_reference/OpenBlocks-1.12.2/` remains read-only.

## Feature Status

| Stage | Status | Verification |
| --- | --- | --- |
| Core, registries, flags, conditions, networking, XP, DataGen | Done | Java 25 compilation and 26.3 registry bootstrap; recipes, loot, tags, models, blockstates, `en_us`, and `ru_ru` generate. |
| Stage 1: Elevators, Sponge, Fan, Bear Trap | Done | 16 elevator colors retained; GameTests pass. |
| Stage 2: Liquid XP, Tank, Vacuum Hopper, XP Drain/Shower | Done | 1 XP = 20 mB, shared `c:experience`; transactional storage and capability gating verified. |
| Stage 3: Grave, Hang Glider, Luggage, Sleeping Bag, Dev Null | Done | Server backups, `/ob_inventory`, keep-inventory, and persistence GameTests pass. |
| Stage 4: Guides, Canvas/Paint, Sky Blocks, Trophy | Done | GameTests pass; deferred render submission, no retained `VertexBuffer` or direct stencil/OpenGL calls. |
| Stage 5: Machines, utilities, gadgets, optional APIs | Done | Behavior, payload, and output-slot GameTests pass. Optional API artifacts resolve as `compileOnly`; installed-mod plugin behavior is not tested. |
| MIT license and attribution | Done | MIT and OpenMods Team attribution (Mikeemoo, boq) retained. |

## Zero-Error Gate

| Check | Result |
| --- | --- |
| `java -version` | Passed — Temurin 25.0.5.1+2 |
| `gradlew --version` | Passed — Gradle 9.2.1 on Java 25 |
| `compileJava` | Passed — no compiler warnings on the final run |
| `test` | Passed — 29 JUnit tests, 0 failures/errors/skips |
| `runData` | Passed — 26.3 DataGen exits 0 |
| Resource audit | Passed — 217 JSON files parse; 49 model JSON files contain 64 unique texture references; 0 missing PNGs |
| `runGameTestServer` | Passed — 35 tests completed, 0 required failures |
| `runServer` smoke | Passed — server reported `Done`, only Minecraft/NeoForge/OpenBlocks loaded, RCON `stop` issued, Gradle exited 0 |
| `build` | Passed — `build/libs/openblocks-0.3.0-beta.1+neoforge.26.3.jar` (816,979 bytes) |
| Dist safety | Passed — 0 Minecraft/Fabric client imports outside `/client/` paths |
| Tickers | Passed — Grave, Trophy, XP Drain, Guide, and Sky Blocks have no ticker; active machine tickers remain only where required |
| GPU / OpenGL | Passed — 0 `VertexBuffer`, stencil, or `org.lwjgl.opengl` references in source |
| Placeholders | Passed — 0 TODO/FIXME/XXX/HACK/UnsupportedOperationException markers; read-only menu data now syncs through client mirrors |
| Audio assets | Passed — 0 `.ogg` files under `src/main/resources`; gameplay uses vanilla `SoundEvents` |
| XP and shared tag | Passed — 1 XP = 20 mB; generated `c:experience` tag contains both Liquid XP fluids |
| Build ignores | Passed — `build/`, `.gradle/`, `run/`, `_reference/` are ignored by Git |

## Optional Integrations and Remaining Manual Validation

- Curios `17.0.2+26.3`, JEI `31.25.0.136`, and Jade `26.3.5+neoforge` resolve as `compileOnly`; startup without them passed. Their plugin behavior with each mod installed has not been exercised.
- No client visual launch was performed. The build and dedicated-server checks pass, but final in-client rendering/tint inspection remains a manual check.
- Guide configuration packets fail closed unless a Guide-specific `GuideConfigMenuAccess` is open. No Guide configuration menu currently implements this contract; existing Guide configuration remains through its server-side block interaction.

## Release Artifact

The build produced `build/libs/openblocks-0.3.0-beta.1+neoforge.26.3.jar`, ready for client testing. The branch is prepared for curator review and tag `v0.3.0-beta.1+neoforge.26.3`.
