# OpenBlocks Modern — Target Branch Instructions

This branch targets Minecraft 26.3 with NeoForge 26.3.0.119, ModDevGradle 2.0.149, Gradle 9.2.1, and Java 25.

## Architecture and compatibility

- Keep gameplay code in com.openblocks.feature.<name>; shared infrastructure belongs in com.openblocks.core. Keep client renderers, screens, event hooks, and client DataGen under packages whose path includes `/client/` (for example, `com.openblocks.feature.<name>.client` and `com.openblocks.datagen.client`).
- Use official Mojang names from the target Minecraft artifacts. Before using a changed Minecraft or NeoForge API, inspect the resolved 26.3 sources and record verified patterns in docs/NEOFORGE_26_3_CHEATSHEET.md.
- Do not port OpenModsLib, annotation-driven registration, reflection-based synchronization, or ASM transformers. Prefer native NeoForge registries, events, data components, payloads, and capabilities.
- Keep optional Curios, JEI, and Jade dependencies compileOnly and guard integrations with ModList.get().isLoaded(...).
- Preserve feature flags without skipping registration. A disabled feature must stay registered while its recipes, creative visibility, and gameplay handlers are suppressed.
- Preserve the Liquid XP convention of 1 XP = 20 mB and the Common Tag c:experience.
- Keep grave inventory backups on the server and preserve the /ob_inventory recovery command.
- Keep client-only Minecraft imports and rendering code out of common/server packages; register client hooks with NeoForge's client distribution guard. The 26.3 render pipeline uses extraction and deferred submission; Building Guide retains no GPU buffer. If a future feature uses `VertexBuffer`, close it on replacement and unload.
- Use NeoForge 26.3 transactional `ResourceHandler` capabilities and commit successful operations with `Transaction`; do not restore removed legacy `IItemHandler`/`IFluidHandler` APIs.
- Keep MIT licensing and attribution to the OpenMods Team (Mikeemoo, boq).

## Porting protocol

1. Read docs/DECISIONS.md, docs/STATUS.md, docs/ASSET_AUDIT.md, and the NeoForge 1.21.1 source baseline recorded in Git history. Treat _reference/ as read-only; the requested `_reference/neoforge-1.21.1/` directory is not present in this checkout.
2. Mark the active stage In Progress in docs/STATUS.md before implementation.
3. Migrate the core and generated resources, then feature stages 1–5 in order. Check each API against the 26.3 artifacts.
4. Keep recipes, simple models, loot tables, blockstates, translations, and tags in DataGen.
5. Preserve and update JUnit 5 tests and NeoForge GameTests for migrated behavior and network validation.
6. Verify compileJava, test, runData, runGameTestServer, dedicated runServer startup/shutdown, build, common/client import separation, and GPU-resource ownership. Do not mark a stage Done until its target-version checks pass.
7. Keep the status report factual; distinguish 1.21.1 baseline behavior from verified 26.3 behavior.
