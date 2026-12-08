# Changelog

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
