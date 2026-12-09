# Project Status — OpenBlocks Modern (Minecraft 26.1.2 / Fabric)

> **Active target: Minecraft 26.1.2 / Fabric / Java 25.** Work is isolated on branch `codex/mc-26.1.2-fabric`; the accepted NeoForge 26.3 branch and Fabric 1.21.1 baseline are unchanged.

## Minecraft 26.1.2 Port Tracker

| Area | Status | Notes |
| --- | --- | --- |
| Isolated worktree and branch | Done | Based on completed `fabric/1.21.1`; NeoForge 26.3 worktree remains untouched |
| Java 25 / Gradle 9.9.3 / Loom 1.18.2 / Loader 0.20.1 / Fabric API 0.155.4 | Done | JDK 25.0.5.1, Minecraft 26.1.2 |
| Common and client API migration | Done | Common/client compilation passes; registry keys, persistence, payloads, client rendering and DataGen migrated |
| DataGen, assets, and resources | Done | `runDatagen` exit 0; 373 files written/updated; 64 model files checked, 0 missing mod PNGs; 0 `.ogg` assets |
| JUnit and GameTests | Done | 32 JUnit tests and all 36 Fabric GameTests pass |
| Dedicated server smoke-test | Done | Loads without optional integrations, reaches `Done (2.312s)!`, clean `stop`, exit 0 |
| Final jar | Done | `build/libs/openblocks-fabric-0.2.0-beta.1+fabric.26.1.2.jar` — 765,954 bytes |

> Reference baseline: completed Fabric 1.21.1 port. The `Stage Tracker` below records feature parity and historical baseline details.

## 26.1.2 Acceptance Notes

- **API fixes found during runtime validation:** set registry keys on every `BlockBehaviour.Properties` and `Item.Properties` before construction; recipes now use vanilla dye items; Canvas returns a defensive render-data array; GameTests use the restored `openblocks:empty_arena` structure and Fabric's `maxTicks` attribute for delayed checks.
- **Current rendering:** Building Guide geometry is emitted through deferred render state/collector APIs; persistent `VertexBuffer` ownership has been removed. Sky Blocks use the current end-portal render type without OpenGL stencil calls.
- **Optional integrations:** Trinkets, JEI, and Jade are `compileOnly`/optional entrypoints. The GameTest and dedicated-server runs used only Fabric API and the mod.
- **Item tag localization:** generated English and Russian names for the common and Trinkets item tags; verbose dedicated-server startup reports no missing translations.
- **Zero-error gate:** `compileJava`, `compileClientJava`, `test`, `runDatagen`, `runGameTest`, dedicated `runServer --args="--nogui"`, and `build` all exit 0; JUnit 32/32 and GameTests 36/36 pass. JDK 25.0.5.1, Gradle 9.9.3, Loom 1.18.2, Loader 0.20.1, and Fabric API 0.155.4+26.1.2 were used.
- **Final artifact:** `build/libs/openblocks-fabric-0.2.0-beta.1+fabric.26.1.2.jar` (765,954 bytes); source JAR `openblocks-fabric-0.2.0-beta.1+fabric.26.1.2-sources.jar` (489,531 bytes) is also produced.
- **Final build:** pending the last clean verification pass.

## Stage Tracker — Feature Coverage from the 1.21.1 Baseline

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
| Big Button | Этап 1 | Done | Done | `Stage5GameTests` | Настраиваемая длительность импульса (20–200 тиков) |
| Target | Этап 1 | Done | Done | — | Редстоун-сигнал по точности попадания снаряда |
| Path | Этап 1 | Done | Done | — | Низкопрофильный декоративный блок дорожки |
| Rope Ladder | Этап 1 | Done | Done | `Stage5GameTests` | `minecraft:climbable`, авто-развёртывание вниз, каскадное разрушение |
| Vacuum Hopper | Этап 2 | Done | Done | `Stage2GameTests` | 9 слотов (`InventoryStorage`), `SingleFluidStorage` (droplets), стороны, Menu/Screen, `VacuumHopperSidePayload` |
| Liquid XP (`c:experience`, ведро, droplets) | Этап 2 | Done | Done | `Stage2GameTests` | `1 XP = 20 mB = 1 620 droplets`, `c:experience`, `c:buckets`, `SimpleFluidRenderHandler` |
| Tank | Этап 2 | Done | Done | `Stage2GameTests` | `TankData` + `copy_components`, троттлинг выравнивания, BER (`FluidVariantRendering`) |
| XP Drain | Этап 2 | Done | Done | `Stage2GameTests` | Без `BlockEntityTicker` (`entityInside`), слив XP игрока и сфер в `FluidStorage.SIDED` снизу |
| XP Shower | Этап 2 | Done | Done | `Stage2GameTests` | Любой `c:experience` флюид с тыла через `FluidStorage.SIDED`, пауза по редстоуну |
| XP Bottler | Этап 2 | Done | Done | `Stage5GameTests` | `SingleFluidStorage` (`324,000` droplets), `12,960` droplets за пузырёк, Menu/Screen |
| Auto Anvil | Этап 2 | Done | Done | `XpMachineMathTest` | Ремонт/объединение чар за `c:experience` (droplets), Menu/Screen |
| Auto Enchantment Table | Этап 2 | Done | Done | `XpMachineMathTest` | Книжные полки, `AutoEnchantmentSelectPayload`, Menu/Screen |
| Grave | Этап 3 | Done | Done | Done | Done |
| Hang Glider | Этап 3 | Done | Done | Done | Done |
| Luggage | Этап 3 | Done | Done | Done | Done |
| Sleeping Bag | Этап 3 | Done | Done | Done | Done |
| Dev Null | Этап 3 | Done | Done | Done | Done |
| Cursor | Этап 3 | Done | Done | `Stage5GameTests` | `CursorTargetData`, проверка `cursorMaxDistance` и `level.isLoaded(...)` |
| Golden Egg | Этап 3 | Done | Done | — | Призыв `MiniMeEntity` с рендером скина владельца |
| Building Guide | Этап 4 | Done | Done | `GuideShapeTest` + `Stage4GameTests` | `GuideVboManager` (`VertexBuffer#close()`), `GuideConfigPayload`, 8 фигур |
| Canvas / Paint system | Этап 4 | Done | Done | `PaintColorMathTest` + `Stage4GameTests` | FRAPI `CanvasBakedModel`, `RenderDataBlockEntity`, `PaintMixer` (324,000 droplets / `c:milk`) |
| Sky Blocks | Этап 4 | Done | Done | `Stage4GameTests` | `RenderType.endPortal()` без Stencil Buffer, `POWERED` + `isActive` |
| Trophy | Этап 4 | Done | Done | `Stage4GameTests` | 12 мобов (`TrophyData` + `copy_components`), кулдаун, try/catch BER + очистка кэша |
| Sonic Glasses | Этап 5 | Done | Done | — | `SoundManager#addListener` (Zero-Mixin), слот шлема / Trinkets |
| Height Map / Projector | Этап 5 | Done | Done | — | `CartographerItem`, `HeightMapData`, `ProjectorBlockEntityRenderer` |
| Item Cannon | Этап 5 | Done | Done | `BallisticsMathTest` | `PointerItem`, `CannonTargetData`, выстрел по фронту редстоуна |
| Sprinkler | Этап 5 | Done | Done | — | `SingleFluidStorage` (`81,000` droplets), костная мука, троттлинг |
| Block Breaker & Block Placer | Этап 5 | Done | Done | `Stage5GameTests` | Фронт редстоуна (`false -> true`), выгрузка в тыльный `ItemStorage.SIDED` |
| Slimalizer | Этап 5 | Done | Done | `Stage5GameTests` | `WorldgenRandom.seedSlimeChunk` |
| Heal Block | Этап 5 | Done | Done | — | Без рецепта (креатив/карты) |
| Trinkets / JEI / Jade compatibility | Этап 5 | Done | Done | `compileJava` (`modCompileOnly`) | `TrinketsCompat` (`IGraveExtraInventoryProvider`), `OpenBlocksJeiPlugin`, `OpenBlocksJadePlugin` |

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

## Stage 5 Verification (Final Mechanisms, Utilities & Compat)

- `runDatagen`: exit 0 (`358` generated JSON files under `src/main/generated/`, including Stage 5 blockstates, models, loot tables, `minecraft:climbable` / `mineable/pickaxe` / `trinkets:*` tags, conditional recipes без `heal_block`, `en_us`/`ru_ru`).
- `compileJava compileClientJava`: exit 0 (`modCompileOnly` API для Trinkets, JEI Fabric и Jade Fabric скомпилированы; `0` `net.minecraft.client` / `net.fabricmc.fabric.api.client` импортов в `src/main/java/`; `0` `.ogg` файлов в `src/main/resources/`).
- `test`: exit 0 (`32` JUnit 5 теста пройдено: `XpUtilsTest` `17`, `FanMathTest` `2`, `GuideShapeTest` `4`, `PaintColorMathTest` `3`, `BallisticsMathTest` `3`, `XpMachineMathTest` `3`; `0` failures, `0` errors, `0` skipped).
- `runGametest`: exit 0 (`28/28` Fabric GameTests пройдено за `1.932 s` в чистом рантайме без Trinkets/JEI/Jade: `2` Foundation + `6` `Stage1GameTests` + `5` `Stage2GameTests` + `5` `Stage3GameTests` + `5` `Stage4GameTests` + `5` `Stage5GameTests`).
- `build`: exit 0 (`build/libs/openblocks-fabric-0.1.0-fabric.0.jar`, `777,317` bytes).

## Deep Acceptance Audit (`v0.1.0-beta.1+fabric.1.21.1`)

- **Hardening & Versioning:** `PaintMixerMixPayload` and `AutoEnchantmentSelectPayload` hardened with `player.serverLevel().isLoaded(payload.pos())`; `gradle.properties` updated to `mod_version=0.1.0-beta.1+fabric.1.21.1`.
- **Integration Coverage:** Added `AcceptanceGameTests` (`7` `@GameTest` scenarios covering Stage 3–5 flows and negative security checks) registered in `fabric.mod.json`.
- **Zero-Error Gate:**
  - `runDatagen`: exit 0 (`366` generated files under `src/main/generated/`; `69/69` `.textures` paths resolved to `.png`, `0` missing).
  - `compileJava compileClientJava`: exit 0 (`0` client imports in `src/main/java/`, `0` `.ogg` files in `src/main/resources/`, `0` stub markers, `7` `MenuScreens.register` calls, strictly `2` `@Inject` mixins).
  - `test`: exit 0 (`32` JUnit 5 tests passed: `XpUtilsTest` `17`, `FanMathTest` `2`, `GuideShapeTest` `4`, `PaintColorMathTest` `3`, `BallisticsMathTest` `3`, `XpMachineMathTest` `3`; `0` failures, `0` errors, `0` skipped).
  - `runGametest`: exit 0 (`35/35` Fabric GameTests passed in `3.978 s`: `2` Foundation + `6` `Stage1GameTests` + `5` `Stage2GameTests` + `5` `Stage3GameTests` + `5` `Stage4GameTests` + `5` `Stage5GameTests` + `7` `AcceptanceGameTests`).
  - `runServer` Smoke-Test (`--nogui`): exit 0 (`Done (0.801s)!`, zero mod/mixin/recipe/tag/command errors, clean `stop`).
  - `build`: exit 0 (`build/libs/openblocks-fabric-0.1.0-beta.1+fabric.1.21.1.jar`, `788,097` bytes; `openblocks-fabric-0.1.0-beta.1+fabric.1.21.1-sources.jar`, `509,325` bytes).
- **Documentation & Status:** `ADR-013` recorded in `docs/DECISIONS.md`; `README.md` and `CHANGELOG.md` updated for Fabric `1.21.1`. **Done / Ready for `v0.1.0-beta.1+fabric.1.21.1`**.
