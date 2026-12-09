# Open Blocks Remake (`v0.3.0-beta.1+neoforge.26.3`)

Clean-room port of **OpenBlocks Modern** for **Minecraft 26.3** on **NeoForge** (Java 25).

## Key Features
- **Movement & World:** 16 colored Elevators (`openblocks:elevators`), Rope Ladder, Path, Sponge & Sponge on a Stick, Fan, Bear Trap, Big Button, Target, Slimalizer, Heal Block (Creative).
- **Liquid XP & Machines:** Liquid XP (`c:experience`, `1 XP = 20 mB`), Tank (connected equalization + BER), Vacuum Hopper, XP Drain, XP Shower, XP Bottler, Auto Anvil, Auto Enchantment Table.
- **Storage, Mobility & Graves:** Player Graves with compressed server backups (`/ob_inventory`), Hang Glider, Luggage (including Lightning Special 54-slot variant), Sleeping Bag (zero-Mixin), `/dev/null`.
- **Rendering & Paint:** Building Guide & Enhanced Building Guide (deferred rendering, no retained VBO), Canvas & Paint Mixer (CMYK mixing, Paint Brush, Paint Can, Squeegee), Sky Blocks (Sodium/Iris-safe `RenderType.endPortal()`), Mob Trophies.
- **Automation & Gadgets:** Sprinkler, Block Breaker, Block Placer, Item Cannon & Pointer, Golden Egg & Mini-Me, Cursor, Sonic Glasses, Cartographer & Map Projector.
- **Optional Integrations:** Curios (`back`/`head` slots + Grave inventory capture), JEI (machine & gadget info), Jade (Tank, Grave, and XP machine tooltips).

Build versions: Minecraft 26.3, NeoForge 26.3.0.119, ModDevGradle 2.0.149, Gradle 9.2.1, Java 25. Optional Curios 17.0.2+26.3, JEI 31.25.0.136, and Jade 26.3.5 APIs are compile-only and guarded at runtime. Their plugin behavior has not been exercised with those mods installed.

## Build & Verification
```powershell
.\gradlew.bat runData
.\gradlew.bat test
.\gradlew.bat runGameTestServer
.\gradlew.bat runServer
.\gradlew.bat build
```

The `runServer` development run configuration already passes `--nogui`.

## License
MIT License (see `LICENSE`). All gameplay sound effects use native vanilla Minecraft `SoundEvents`.
