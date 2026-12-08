# Project Status — Open Blocks Remake (MC 1.21.1 / NeoForge)

> Legend: `Not Started` | `In Progress` | `In Review` | `Done`

## Stage Tracker

| Фича | Этап | Статус | DataGen | Tests/GameTest | Примечания |
| --- | --- | --- | --- | --- | --- |
| Инициализация Git, `.gitignore`, ветка `feat/stage-0-foundation` | Этап 0 | Done | — | — | Репозиторий настроен, `_reference/` исключён |
| Аудит лицензии и ассетов 1.12.2 (`docs/ASSET_AUDIT.md`) | Этап 0 | Done | — | — | MIT + OpenMods Team сохранены |
| Сборка Gradle / ModDevGradle / Parchment / JUnit 5 / CI | Этап 0 | Done | — | `XpUtilsTest` | Проверены `compileJava`, `test`, `runData`, `build`, `runGameTestServer` |
| Память агента (`AGENTS.md`, `DECISIONS.md`, `NEOFORGE_1_21_1_CHEATSHEET.md`) | Этап 0 | Done | — | — | ADR-001..006 и проверенные сниппеты 1.21.1 |
| Каркас ядра (`OpenBlocks`, `Config`, реестры, `XpUtils`, `ModNetworking`, DataGen) | Этап 0 | Done | `en_us` / `ru_ru` | `XpUtilsTest`, `FoundationGameTests` | Без игровых фич (строго фундамент) |
| Elevator (16 цветов + тег `openblocks:elevators`) | Этап 1 | Done | Done | `Stage1GameTests` (3 теста) | Серверная валидация, кулдаун, XP через `XpUtils`, цвет |
| Sponge | Этап 1 | Done | Done | `Stage1GameTests` (1 тест) | Осушение жидкостей + снятие `WATERLOGGED`, защита от рекурсии |
| Sponge on a Stick | Этап 1 | Done | Done | `Stage1GameTests` / `runData` | Прочность 256, без траты в креативе |
| Fan | Этап 1 | Done | Done | `FanMathTest` + `Stage1GameTests` | `FACING` + `POWERED`, сила/дальность от редстоуна, блокировка стенами |
| Bear Trap | Этап 1 | Done | Done | `Stage1GameTests` (1 тест) | Захват `entityInside`, удержание, редстоун / ПКМ |
| Big Button | Этап 5 | Done | Done | `BigButtonBlock` | Настраиваемый импульс (20/40/60/100/200 тиков по Shift+ПКМ) |
| Target | Этап 5 | Done | Done | `TargetBlock` | Редстоун-сигнал пропорционально точности попадания стрелы |
| Path | Этап 5 | Done | Done | `PathBlock` | Низкий декоративный блок дорожки (`1.5px`) |
| Rope Ladder | Этап 5 | Done | Done | `Stage5GameTests` | Авто-разворачивание вниз + каскадный слом |
| Vacuum Hopper | Этап 2 | Done | Done | `Stage2GameTests` (1 тест) | 10 слотов, 1100 mB танк XP, раздельная настройка сторон + `invalidateCapabilities`, Menu/Screen |
| Liquid XP (`c:experience`, ведро) | Этап 2 | Done | Done | `Stage2GameTests` | `1 XP = 20 mB`, общий тег `c:experience`, светимость 10, `RegisterClientExtensionsEvent` |
| Tank | Этап 2 | Done | Done | `Stage2GameTests` (1 тест) | `SimpleFluidContent` + `copy_components`, выравнивание, BER (`MultiBufferSource`) |
| XP Drain | Этап 2 | Done | Done | `Stage2GameTests` (1 тест) | Без `BlockEntityTicker` (`entityInside`), слив XP игрока и сфер в нижний `IFluidHandler` |
| XP Shower | Этап 2 | Done | Done | `Stage2GameTests` (1 тест) | Любой `c:experience` флюид с тыла, спавн `ExperienceOrb`, пауза по редстоуну |
| XP Bottler | Этап 5 | Done | Done | `Stage5GameTests` | `c:experience` (`160 mB`) + стеклянный пузырёк -> пузырёк опыта, Menu/Screen + Capabilities |
| Auto Anvil | Этап 5 | Done | Done | `XpMachineMathTest` | Ремонт/объединение за Liquid XP (`c:experience`), Menu/Screen + Capabilities |
| Auto Enchantment Table | Этап 5 | Done | Done | `XpMachineMathTest` | Зачарование за Liquid XP, подсчёт книжных полок, `AutoEnchantmentSelectPayload` |
| Grave | Этап 3 | Done | Done | `Stage3GameTests` (1 тест) | `LOWEST`, защита `BlockEntity`/бедрока/пустоты, `keepInventory`, сжатые бэкапы + `/ob_inventory`, `IGraveExtraInventoryProvider` |
| Hang Glider | Этап 3 | Done | Done | `Stage3GameTests` (1 тест) | `AttachmentType` + `GliderSyncPayload`, единая физика, `GliderLayerRenderer` |
| Luggage | Этап 3 | Done | Done | `Stage3GameTests` (1 тест) | 27/54 слота, неуязвимость, AI, перенос в `LuggageData`, `LuggageModel` + `LuggageRenderer` |
| Sleeping Bag | Этап 3 | Done | Done | `Stage3GameTests` (1 тест) | Zero-Mixin (`PlayerSetSpawnEvent` + `CanContinueSleepingEvent` + `PlayerWakeUpEvent`) |
| Dev Null | Этап 3 | Done | Done | `Stage3GameTests` (1 тест) | `DevNullData`, перехват `ItemEntityPickupEvent.Pre`, установка блока, `DevNullScreen` |
| Cursor | Этап 5 | Done | Done | `Stage5GameTests` | `CursorTargetData`, проверка дистанции (`CURSOR_MAX_DISTANCE`) и `level.isLoaded` |
| Golden Egg | Этап 5 | Done | Done | `MiniMeEntity` | Призыв `MiniMeEntity` (копия владельца с безопасной очисткой) |
| Building Guide | Этап 4 | Done | Done | `GuideShapeTest` + `Stage4GameTests` | VBO lifecycle; server radius clamping |
| Canvas / Paint system | Этап 4 | Done | Done | `PaintColorMathTest` + `Stage4GameTests` | `CanvasBakedModel` + `ModelData`; Mixer, Brush, Paint Can, Squeegee |
| Sky Blocks | Этап 4 | Done | Done | `Stage4GameTests` | Exposed portal faces use `RenderType.endPortal()`; no ticker or stencil |
| Trophy | Этап 4 | Done | Done | `Stage4GameTests` | `TrophyData`, `copy_components`, cached safe BER, cooldown actions |
| Sonic Glasses | Этап 5 | Done | Done | `GadgetsClientEvents` | Шлем с визуализацией источников звуков на клиенте (+ слот Curios) |
| Height Map / Projector | Этап 5 | Done | Done | `CartographerItem` | `HeightMapData` + 3D-голограмма в `ProjectorBlockEntityRenderer` |
| Item Cannon | Этап 5 | Done | Done | `BallisticsMathTest` | `PointerItem` (`CannonTargetData`) + баллистика `BallisticsMath` |
| Sprinkler | Этап 5 | Done | Done | `SprinklerBlockEntity` | Вода + костная мука с троттлингом `SPRINKLER_INTERVAL_TICKS` |
| Block Breaker & Block Placer | Этап 5 | Done | Done | `Stage5GameTests` | Срабатывание строго по переднему фронту `POWERED`, уважение `destroySpeed < 0` |
| Slimalizer | Этап 5 | Done | Done | `Stage5GameTests` | Определение Slime Chunk через `WorldgenRandom.seedSlimeChunk` |
| Heal Block | Этап 5 | Done | Done | — | Креативный блок без крафта, лечит игрока наступившего сверху |
| Curios / JEI / Jade compatibility | Этап 5 | Done | — | — | `compileOnly` + барьер `ModList.isLoaded(...)` в `com.openblocks.compat.*` |
| Sound provenance audit / replacement | Этап 5 | Done | — | — | Закрыт в `ASSET_AUDIT.md`: 28 спорных `.ogg` заменены на ванильные `SoundEvents` |

## Stage 4 Verification

- `runData`: exit 0; 254 generated JSON resources cached under `src/generated/resources/`.
- `compileJava`, `test`, `build`, and `runGameTestServer`: exit 0.
- Automated coverage: 23 JUnit tests and 20 GameTests passed; Stage 4 adds 7 JUnit tests and 4 GameTests.
- Dist Safety audit found no `net.minecraft.client.*` imports outside client packages.
- Guide VBOs close on rebuild, block removal, chunk unload, and client-level unload.

## Stage 5 & Final Acceptance Verification (`v0.1.0-beta.1`)

- `runData`: exit 0; 363 generated files under `src/generated/resources/`; 64/64 unique model texture references verified against `.png` files on disk (`0` missing).
- `test`: exit 0; 29 JUnit tests (`XpUtilsTest`: 15, `FanMathTest`: 1, `GuideShapeTest`: 4, `PaintColorMathTest`: 3, `BallisticsMathTest`: 3, `XpMachineMathTest`: 3).
- `runGameTestServer`: exit 0; 32 GameTests passed in 1.720 s (Stages 0–5 + `AcceptanceGameTests`, without Curios/JEI/Jade on runtime classpath).
- `runServer` (Dedicated Server Smoke-Test): exit 0; clean boot (`Done (0.419s)`), loaded `openblocks-common.toml` and `1364` recipes, clean shutdown via RCON `stop` (`All dimensions are saved`), `0` mod/runtime errors.
- `build`: exit 0; packaged `build/libs/openblocks-0.1.0-beta.1.jar` (786,656 bytes).
- Dist Safety & Clean-Room audits: `0` `net.minecraft.client.*` imports outside `client/` packages, `0` `TODO`/`FIXME`/`XXX`/`HACK` markers, `0` unverified `.ogg` files in `src/main/resources/`.
