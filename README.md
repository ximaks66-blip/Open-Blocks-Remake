# Open Blocks Remake — Fabric (`v0.3.0-beta.1+fabric.26.3`)

Clean-room port of **OpenBlocks Modern** for **Minecraft 26.3** on **Fabric**. This branch uses Java 25, Fabric Loader `0.20.1`, Fabric API `0.169.0+26.3`, Loom `1.19.7`, and Gradle `9.8.2`. The Fabric 26.1.2 port is the migration reference; the accepted NeoForge 26.3 release remains independent.

## Key Features
- **Movement & World:** 16 colored Elevators (`openblocks:elevators`), Rope Ladder, Path, Sponge & Sponge on a Stick, Fan, Bear Trap, Big Button, Target, Slimalizer, Heal Block (Creative).
- **Liquid XP & Machines:** Liquid XP (`c:experience`, `1 XP = 20 mB = 1,620 droplets`), Tank (connected equalization + BER), Vacuum Hopper, XP Drain, XP Shower, XP Bottler, Auto Anvil, Auto Enchantment Table.
- **Storage, Mobility & Graves:** Player Graves with compressed server backups (`/ob_inventory`), Hang Glider, Luggage (including Lightning Special 54-slot variant), Sleeping Bag (zero-Mixin via `EntitySleepEvents`), `/dev/null`.
- **Rendering & Paint:** Building Guides use deferred render state and collector geometry; Canvas exposes immutable render-data copies and block tint colors; Paint Mixer (CMYK mixing), Paint Brush, Paint Can, Squeegee, Sky Blocks (`endPortal()` render type), and Mob Trophies.
- **Automation & Gadgets:** Sprinkler, Block Breaker, Block Placer, Item Cannon & Pointer (`BallisticsMath`), Golden Egg & Mini-Me, Cursor, Sonic Glasses, Cartographer & Map Projector.
- **Optional Integrations:** Trinkets (`trinkets:chest/back` & `trinkets:head/hat` + Grave extra inventory capture), JEI (machine & gadget info), Jade (Tank, Grave, and XP machine tooltips).

## Build & Verification

Use JDK 25 for Gradle and run these checks from the repository root:

```powershell
.\gradlew.bat compileJava compileClientJava
.\gradlew.bat test
.\gradlew.bat runDatagen
.\gradlew.bat runGameTest
.\gradlew.bat runServer --args="--nogui"
.\gradlew.bat build
```

See `docs/STATUS.md` for the current verification results and `docs/FABRIC_26_3_CHEATSHEET.md` for checked API migrations.

The 26.3 build passes common/client compilation, all 32 JUnit tests, DataGen, all 36 GameTests, dedicated-server startup/shutdown, and `build` on JDK 25.0.5.1.

## License
MIT License (see `LICENSE`), with original OpenMods Team attribution (Mikeemoo, boq). All gameplay sound effects use native vanilla Minecraft `SoundEvents`.
