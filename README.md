# Open Blocks Remake — Fabric (`v0.1.0-beta.1+fabric.1.21.1`)

Clean-room port of **OpenBlocks** for **Minecraft 1.21.1** on **Fabric** (Java 21, Fabric Loom `splitEnvironmentSourceSets()`, Fabric Transfer API).

## Key Features
- **Movement & World:** 16 colored Elevators (`openblocks:elevators`), Rope Ladder, Path, Sponge & Sponge on a Stick, Fan, Bear Trap, Big Button, Target, Slimalizer, Heal Block (Creative).
- **Liquid XP & Machines:** Liquid XP (`c:experience`, `1 XP = 20 mB = 1,620 droplets`), Tank (connected equalization + BER), Vacuum Hopper, XP Drain, XP Shower, XP Bottler, Auto Anvil, Auto Enchantment Table.
- **Storage, Mobility & Graves:** Player Graves with compressed server backups (`/ob_inventory`), Hang Glider, Luggage (including Lightning Special 54-slot variant), Sleeping Bag (zero-Mixin via `EntitySleepEvents`), `/dev/null`.
- **Rendering & Paint:** Building Guide & Enhanced Building Guide (VBO-cached), Canvas (`ForwardingBakedModel` + `ColorProviderRegistry`) & Paint Mixer (CMYK mixing, Paint Brush, Paint Can, Squeegee), Sky Blocks (Sodium/Iris-safe `RenderType.endPortal()`), Mob Trophies.
- **Automation & Gadgets:** Sprinkler, Block Breaker, Block Placer, Item Cannon & Pointer (`BallisticsMath`), Golden Egg & Mini-Me, Cursor, Sonic Glasses, Cartographer & Map Projector.
- **Optional Integrations:** Trinkets (`trinkets:chest/back` & `trinkets:head/hat` + Grave extra inventory capture), JEI (machine & gadget info), Jade (Tank, Grave, and XP machine tooltips).

## Build & Verification
```powershell
.\gradlew.bat runDatagen
.\gradlew.bat compileJava compileClientJava
.\gradlew.bat test
.\gradlew.bat runGametest
.\gradlew.bat build
```

## License
MIT License (see `LICENSE`). All gameplay sound effects use native vanilla Minecraft `SoundEvents`.
