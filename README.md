# Open Blocks Remake (`v0.1.0-beta.1`)

Clean-room rewrite of **OpenBlocks** for **Minecraft 1.21.1** on **NeoForge** (Java 21).

## Key Features
- **Movement & World:** 16 colored Elevators (`openblocks:elevators`), Rope Ladder, Path, Sponge & Sponge on a Stick, Fan, Bear Trap, Big Button, Target, Slimalizer, Heal Block (Creative).
- **Liquid XP & Machines:** Liquid XP (`c:experience`, `1 XP = 20 mB`), Tank (connected equalization + BER), Vacuum Hopper, XP Drain, XP Shower, XP Bottler, Auto Anvil, Auto Enchantment Table.
- **Storage, Mobility & Graves:** Player Graves with compressed server backups (`/ob_inventory`), Hang Glider, Luggage (including Lightning Special 54-slot variant), Sleeping Bag (zero-Mixin), `/dev/null`.
- **Rendering & Paint:** Building Guide & Enhanced Building Guide (VBO-cached), Canvas & Paint Mixer (CMYK mixing, Paint Brush, Paint Can, Squeegee), Sky Blocks (Sodium/Iris-safe `RenderType.endPortal()`), Mob Trophies.
- **Automation & Gadgets:** Sprinkler, Block Breaker, Block Placer, Item Cannon & Pointer, Golden Egg & Mini-Me, Cursor, Sonic Glasses, Cartographer & Map Projector.
- **Optional Integrations:** Curios (`back`/`head` slots + Grave inventory capture), JEI (machine & gadget info), Jade (Tank, Grave, and XP machine tooltips).

## Build & Verification
```powershell
.\gradlew.bat runData
.\gradlew.bat test
.\gradlew.bat build
.\gradlew.bat runGameTestServer
```

## License
MIT License (see `LICENSE`). All gameplay sound effects use native vanilla Minecraft `SoundEvents`.
