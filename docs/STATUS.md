# Project Status — OpenBlocks Modern (MC 1.21.1 / Fabric)

> Legend: `Not Started` | `In Progress` | `In Review` | `Done`
> Reference baseline: NeoForge 1.21.1 `v0.1.0-beta.1`

## Stage Tracker

| Фича | Этап | Статус | DataGen | Tests/GameTest | Примечания |
| --- | --- | --- | --- | --- | --- |
| Инициализация Git, `.gitignore`, ветка `feat/fabric-stage-0-foundation` | Этап 0 | Done | — | — | Чистая ветка от `main`, `_reference/` исключён |
| Сборка Gradle / Fabric Loom (`fabric-loom-remap`) / MojMap + Parchment / JUnit 5 / CI | Этап 0 | Done | — | `XpUtilsTest` | `splitEnvironmentSourceSets()`, `runDatagen`, `runGametest` |
| Память агента (`AGENTS.md`, `DECISIONS.md`, `FABRIC_1_21_1_CHEATSHEET.md`) | Этап 0 | Done | — | — | ADR-001..007 для Fabric 1.21.1 |
| Каркас ядра (`OpenBlocks`, `OpenBlocksConfig`, `FeatureEnabledResourceCondition`, реестры, `XpUtils`, `ModNetworking`, DataGen) | Этап 0 | Done | `en_us` / `ru_ru` | `XpUtilsTest`, `FoundationGameTests` | Без игровых фич; `1 XP = 1,620 droplets` |
| Elevator (16 цветов + тег `openblocks:elevators`) | Этап 1 | Done | Done | `Stage1GameTests` (3 теста) | `ColorProviderRegistry`, `ElevatorTeleportPayload`, серверная валидация, XP через `XpUtils` |
| Sponge | Этап 1 | Done | Done | `Stage1GameTests` | `SpongeHelper` (`ThreadLocal`), `WATERLOGGED`, `spongeBurnOnLava` |
| Sponge on a Stick | Этап 1 | Done | Done | `Stage1GameTests` | Прочность 256, без траты в креативе |
| Fan | Этап 1 | Done | Done | `FanMathTest` + `Stage1GameTests` | `FACING` + `POWERED`, быстрый выход без сигнала, `FanMath` |
| Bear Trap | Этап 1 | Done | Done | `Stage1GameTests` | `entityInside`, удержание, ПКМ / редстоун, компаратор |
| Big Button | Этап 1 | Not Started | — | — | — |
| Target | Этап 1 | Not Started | — | — | — |
| Path | Этап 1 | Not Started | — | — | — |
| Rope Ladder | Этап 1 | Not Started | — | — | — |
| Vacuum Hopper | Этап 2 | Done | Done | `Stage2GameTests` | 9 слотов (`InventoryStorage`), `SingleFluidStorage` (droplets), стороны, Menu/Screen, `VacuumHopperSidePayload` |
| Liquid XP (`c:experience`, ведро, droplets) | Этап 2 | Done | Done | `Stage2GameTests` | `1 XP = 20 mB = 1 620 droplets`, `c:experience`, `c:buckets`, `SimpleFluidRenderHandler` |
| Tank | Этап 2 | Done | Done | `Stage2GameTests` | `TankData` + `copy_components`, троттлинг выравнивания, BER (`FluidVariantRendering`) |
| XP Drain | Этап 2 | Done | Done | `Stage2GameTests` | Без `BlockEntityTicker` (`entityInside`), слив XP игрока и сфер в `FluidStorage.SIDED` снизу |
| XP Shower | Этап 2 | Done | Done | `Stage2GameTests` | Любой `c:experience` флюид с тыла через `FluidStorage.SIDED`, пауза по редстоуну |
| XP Bottler | Этап 2 | Not Started | — | — | — |
| Auto Anvil | Этап 2 | Not Started | — | — | — |
| Auto Enchantment Table | Этап 2 | Not Started | — | — | — |
| Grave | Этап 3 | Done | Done | Done | Done |
| Hang Glider | Этап 3 | Done | Done | Done | Done |
| Luggage | Этап 3 | Done | Done | Done | Done |
| Sleeping Bag | Этап 3 | Done | Done | Done | Done |
| Dev Null | Этап 3 | Done | Done | Done | Done |
| Cursor | Этап 3 | Not Started | — | — | — |
| Golden Egg | Этап 3 | Not Started | — | — | — |
| Building Guide | Этап 4 | Done | Done | `GuideShapeTest` + `Stage4GameTests` | `GuideVboManager` (`VertexBuffer#close()`), `GuideConfigPayload`, 8 фигур |
| Canvas / Paint system | Этап 4 | Done | Done | `PaintColorMathTest` + `Stage4GameTests` | FRAPI `CanvasBakedModel`, `RenderDataBlockEntity`, `PaintMixer` (324,000 droplets / `c:milk`) |
| Sky Blocks | Этап 4 | Done | Done | `Stage4GameTests` | `RenderType.endPortal()` без Stencil Buffer, `POWERED` + `isActive` |
| Trophy | Этап 4 | Done | Done | `Stage4GameTests` | 12 мобов (`TrophyData` + `copy_components`), кулдаун, try/catch BER + очистка кэша |
| Sonic Glasses | Этап 5 | Not Started | — | — | — |
| Height Map / Projector | Этап 5 | Not Started | — | — | — |
| Item Cannon | Этап 5 | Not Started | — | — | — |
| Sprinkler | Этап 5 | Not Started | — | — | — |
| Block Breaker & Block Placer | Этап 5 | Not Started | — | — | — |
| Slimalizer | Этап 5 | Not Started | — | — | — |
| Heal Block | Этап 5 | Not Started | — | — | — |
| Trinkets / JEI / Jade compatibility | Этап 5 | Not Started | — | — | — |

## Stage 0 Verification (Fabric 1.21.1 Foundation)

- `compileJava compileClientJava`: exit 0 (`splitEnvironmentSourceSets()` active; `0` `net.minecraft.client` imports in `src/main/java/`).
- `test`: exit 0 (`XpUtilsTest`: 17 JUnit 5 test cases passed, 0 failures, 0 skipped; verifies vanilla XP math and `50 XP == 81,000 droplets == FluidConstants.BUCKET`).
- `runDatagen`: exit 0 (generated `src/main/generated/assets/openblocks/lang/en_us.json` and `ru_ru.json`).
- `runGametest`: exit 0 (`FoundationGameTests`: 2/2 GameTests passed in 816.9 ms — `configinitializeswithdefaults`, `featureenabledconditionrespectsflag`).
- `build`: exit 0 (`build/libs/openblocks-fabric-0.1.0-fabric.0.jar`, 30,657 bytes).

## Stage 1 Verification (MVP — Elevator, Sponge, Fan, Bear Trap)

- `runDatagen`: exit 0 (`156` generated JSON files under `src/main/generated/`, including `en_us.json`, `ru_ru.json`, blockstates, models, loot tables, tags, and `FeatureEnabledResourceCondition` recipes).
- `compileJava compileClientJava`: exit 0 (`0` `net.minecraft.client` / `net.fabricmc.fabric.api.client` imports in `src/main/java/`).
- `test`: exit 0 (`19` JUnit 5 tests passed: `XpUtilsTest`: `17`, `FanMathTest`: `2`, `0` failures/skipped).
- `runGametest`: exit 0 (`8/8` Fabric GameTests passed in `1.207 s`: `2` Foundation + `6` `Stage1GameTests`).
- `build`: exit 0 (`build/libs/openblocks-fabric-0.1.0-fabric.0.jar`, `156,619` bytes).

## Stage 2 Verification (Liquid XP & Storage)

- `runDatagen`: exit 0 (`185` generated JSON files under `src/main/generated/`, including `Tank` `copy_components` loot table, `c:experience` fluid tag, `c:buckets` item tag, conditional recipes, models, `en_us`/`ru_ru`).
- `compileJava compileClientJava`: exit 0 (`0` `net.minecraft.client` / `net.fabricmc.fabric.api.client` imports in `src/main/java/`).
- `test`: exit 0 (`19` JUnit 5 tests passed: `XpUtilsTest`: `17`, `FanMathTest`: `2`, `0` failures/skipped).
- `runGametest`: exit 0 (`13/13` Fabric GameTests passed in `1.427 s`: `2` Foundation + `6` `Stage1GameTests` + `5` `Stage2GameTests`).
- `build`: exit 0 (`build/libs/openblocks-fabric-0.1.0-fabric.0.jar`, `265,889` bytes).

## Stage 3 Verification (Complex Mechanics & Entities)

- `runDatagen`: exit 0 (`206` generated JSON files under `src/main/generated/`, including `GraveBlock` `minecraft:wither_immune`/`minecraft:dragon_immune` block tags, conditional recipes, models, loot tables, `en_us`/`ru_ru`).
- `compileJava compileClientJava`: exit 0 (`0` `net.minecraft.client` / `net.fabricmc.fabric.api.client` imports in `src/main/java/`).
- `test`: exit 0 (`19` JUnit 5 tests passed, `0` failures, `0` errors, `0` skipped).
- `runGametest`: exit 0 (`18/18` Fabric GameTests passed in `2.048 s`: `2` Foundation + `6` `Stage1GameTests` + `5` `Stage2GameTests` + `5` `Stage3GameTests`).
- `build`: exit 0 (`build/libs/openblocks-fabric-0.1.0-fabric.0.jar`, `380,552` bytes).

## Stage 4 Verification (Complex Rendering & Painting System)

- `runDatagen`: exit 0 (`256` generated JSON files under `src/main/generated/`, including Stage 4 blockstates, models, `Trophy` `copy_components` loot table, `mineable/pickaxe` tags, conditional recipes, `en_us`/`ru_ru`).
- `compileJava compileClientJava`: exit 0 (`0` `net.minecraft.client` / `net.fabricmc.fabric.api.client` imports in `src/main/java/`).
- `test`: exit 0 (`26` JUnit 5 tests passed: `XpUtilsTest`: `17`, `FanMathTest`: `2`, `GuideShapeTest`: `4`, `PaintColorMathTest`: `3`; `0` failures, `0` errors, `0` skipped).
- `runGametest`: exit 0 (`23/23` Fabric GameTests passed in `1.908 s`: `2` Foundation + `6` `Stage1GameTests` + `5` `Stage2GameTests` + `5` `Stage3GameTests` + `5` `Stage4GameTests`).
- `build`: exit 0 (`build/libs/openblocks-fabric-0.1.0-fabric.0.jar`, `519,131` bytes).
