# Project Status — OpenBlocks Modern (MC 1.21.1 / NeoForge)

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
| Big Button | Этап 5 | Not Started | Pending | Pending | Настраиваемый импульс |
| Target | Этап 5 | Not Started | Pending | Pending | Мишень с редстоун-сигналом от точности |
| Path | Этап 5 | Not Started | Pending | Pending | Декоративный блок дорожки |
| Rope Ladder | Этап 5 | Not Started | Pending | Pending | Свисающая верёвочная лестница |
| Vacuum Hopper | Этап 2 | Done | Done | `Stage2GameTests` (1 тест) | 10 слотов, 1100 mB танк XP, раздельная настройка сторон + `invalidateCapabilities`, Menu/Screen |
| Liquid XP (`c:experience`, ведро) | Этап 2 | Done | Done | `Stage2GameTests` | `1 XP = 20 mB`, общий тег `c:experience`, светимость 10, `RegisterClientExtensionsEvent` |
| Tank | Этап 2 | Done | Done | `Stage2GameTests` (1 тест) | `SimpleFluidContent` + `copy_components`, выравнивание, BER (`MultiBufferSource`) |
| XP Drain | Этап 2 | Done | Done | `Stage2GameTests` (1 тест) | Без `BlockEntityTicker` (`entityInside`), слив XP игрока и сфер в нижний `IFluidHandler` |
| XP Shower | Этап 2 | Done | Done | `Stage2GameTests` (1 тест) | Любой `c:experience` флюид с тыла, спавн `ExperienceOrb`, пауза по редстоуну |
| XP Bottler | Этап 5 | Not Started | Pending | Pending | Наполнение бутылочек опыта из Liquid XP |
| Auto Anvil | Этап 5 | Not Started | Pending | Pending | Автоматическая наковальня на Liquid XP |
| Auto Enchantment Table | Этап 5 | Not Started | Pending | Pending | Автоматическое зачарование на Liquid XP |
| Grave | Этап 3 | Done | Done | `Stage3GameTests` (1 тест) | `LOWEST`, защита `BlockEntity`/бедрока/пустоты, `keepInventory`, сжатые бэкапы + `/ob_inventory`, `IGraveExtraInventoryProvider` |
| Hang Glider | Этап 3 | Done | Done | `Stage3GameTests` (1 тест) | `AttachmentType` + `GliderSyncPayload`, единая физика, `GliderLayerRenderer` |
| Luggage | Этап 3 | Done | Done | `Stage3GameTests` (1 тест) | 27/54 слота, неуязвимость, AI, перенос в `LuggageData`, `LuggageModel` + `LuggageRenderer` |
| Sleeping Bag | Этап 3 | Done | Done | `Stage3GameTests` (1 тест) | Zero-Mixin (`PlayerSetSpawnEvent` + `CanContinueSleepingEvent` + `PlayerWakeUpEvent`) |
| Dev Null | Этап 3 | Done | Done | `Stage3GameTests` (1 тест) | `DevNullData`, перехват `ItemEntityPickupEvent.Pre`, установка блока, `DevNullScreen` |
| Cursor | Этап 5 | Not Started | Pending | Pending | Удалённое взаимодействие с блоками |
| Golden Egg | Этап 5 | Not Started | Pending | Pending | Мини-миньон / пасхалка |
| Building Guide | Этап 4 | Done | Done | `GuideShapeTest` + `Stage4GameTests` | VBO lifecycle; server radius clamping |
| Canvas / Paint system | Этап 4 | Done | Done | `PaintColorMathTest` + `Stage4GameTests` | `CanvasBakedModel` + `ModelData`; Mixer, Brush, Paint Can, Squeegee |
| Sky Blocks | Этап 4 | Done | Done | `Stage4GameTests` | Exposed portal faces use `RenderType.endPortal()`; no ticker or stencil |
| Trophy | Этап 4 | Done | Done | `Stage4GameTests` | `TrophyData`, `copy_components`, cached safe BER, cooldown actions |
| Sonic Glasses | Этап 5 | Not Started | Pending | Pending | Визуализация звуков |
| Height Map / Projector | Этап 5 | Not Started | Pending | Pending | Cartographer + голографическая карта |
| Item Cannon | Этап 5 | Not Started | Pending | Pending | Выстрел предметами по траектории |
| Sprinkler | Этап 5 | Not Started | Pending | Pending | Ускорение роста культур с костной мукой |
| Curios / JEI / Jade compatibility | Этап 5 | Not Started | — | — | Необязательные интеграции |
| Sound provenance audit / replacement | Этап 5 | Not Started | — | — | Выполнить до релиза |

## Stage 4 Verification

- `runData`: exit 0; 254 generated JSON resources cached under `src/generated/resources/`.
- `compileJava`, `test`, `build`, and `runGameTestServer`: exit 0.
- Automated coverage: 23 JUnit tests and 20 GameTests passed; Stage 4 adds 7 JUnit tests and 4 GameTests.
- Dist Safety audit found no `net.minecraft.client.*` imports outside client packages.
- Guide VBOs close on rebuild, block removal, chunk unload, and client-level unload.
