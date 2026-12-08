# Changelog

## v0.3.0-beta.1+neoforge.26.3

### Minecraft 26.3 / NeoForge acceptance port
- Updated the target to Minecraft 26.3, NeoForge 26.3.0.119, ModDevGradle 2.0.149, Gradle 9.2.1, and Java 25.
- Migrated item/fluid automation to NeoForge's transactional `ResourceHandler` APIs; updated DataGen to registry bootstrap, `ContextIntProviders`, and the unified `Tags.BlockItems` tags.
- Kept Liquid XP at 1 XP = 20 mB under the shared `c:experience` tag, and retained server-side Grave backups and `/ob_inventory` recovery.
- Added feature-gated Paint Mixer inventory and guarded Tank/Vacuum Hopper fluid capabilities. Prevented external automation from inserting into XP Bottler and Auto Anvil output slots.
- Hardened server payload checks. Guide configuration updates now require a matching Guide-specific open menu; no generic machine menu authorizes them.
- Added GameTests for unrelated-menu packet rejection and machine output-slot insertion rules; updated dedicated-server GameTest player creation to current APIs.
- Removed deprecated `Tags.Items.*` and `GameTestHelper.makeMockServerPlayerInLevel()` usages.
- Verified 49 generated/model JSON definitions and 64 texture links against on-disk PNGs; bundled no `.ogg` files.
- Curios, JEI, and Jade API artifacts resolve as `compileOnly`; runtime plugin behavior with the optional mods installed remains untested.

### Acceptance results
- `compileJava`, `test`, `runData`, `runGameTestServer` (35 tests), `runServer` startup and `stop`, and `build` pass on Java 25.
- Dist safety, non-ticking block, GPU-buffer/OpenGL, placeholder, texture, and `.ogg` audits pass.

## v0.1.0-beta.1
### Stage 5 — Final Features, Compat & Release Gate
- Added Liquid XP machines: **XP Bottler**, **Auto Anvil**, and **Auto Enchantment Table** with `Capabilities.FluidHandler.BLOCK`, `Capabilities.ItemHandler.BLOCK`, menus, screens, and server-validated packets.
- Added automation & utility blocks: **Sprinkler**, **Block Breaker**, **Block Placer**, **Item Cannon** + **Pointer** (`BallisticsMath`), **Big Button**, **Target**, **Path**, **Rope Ladder**, **Slimalizer**, and Creative-only **Heal Block**.
- Added gadgets & entities: **Golden Egg** & **Mini-Me** (`MiniMeEntity`), **Cursor** (chunk-load & distance-safe), **Sonic Glasses** (client sound particles), **Cartographer** & **Map Projector** (3D heightmap hologram).
- Added optional `compileOnly` compat plugins for **Curios**, **JEI**, and **Jade** behind `ModList.isLoaded(...)`.
- Closed sound provenance audit in `docs/ASSET_AUDIT.md` by mapping all sound effects cleanly to vanilla `SoundEvents`.
- Verified with 363 DataGen files (64/64 verified PNG textures), 29 JUnit tests, 32 NeoForge GameTests (`AcceptanceGameTests`), and a full Dedicated Server `runServer` smoke-test (`openblocks-0.1.0-beta.1.jar`).

### Stages 0–4
- Core infrastructure, DataGen, `XpUtils` (`1 XP = 20 mB`), Elevator, Sponge, Fan, Bear Trap, Liquid XP, Tank, Vacuum Hopper, XP Drain/Shower, Grave + `/ob_inventory`, Hang Glider, Luggage, Sleeping Bag, `/dev/null`, Building Guide, Paint/Canvas, Sky Blocks, and Trophy.
