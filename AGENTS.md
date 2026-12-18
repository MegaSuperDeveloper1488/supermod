# AGENTS.md — инструкция для AI-агентов

Краткая шпаргалка, чтобы сразу понять проект и не сломать чужие изменения.

## Что это

Репозиторий `supermod` содержит **несколько отдельных NeoForge-модов для Minecraft 1.21.1**
в одном репозитории. Каждый мод — отдельный Gradle-проект и отдельный jar-файл.

Подробности:
- [`README.md`](README.md) — обзор, ветки, сборка.
- [`docs/PRIESTKNIGHT.md`](docs/PRIESTKNIGHT.md) — активный мод `priestknight`.
- [`docs/GIGAROOM.md`](docs/GIGAROOM.md) — мод `gigaroom`.
- [`docs/EXAMPLEMOD_GRINNER.md`](docs/EXAMPLEMOD_GRINNER.md) — корневой шаблон и Grinner.

## Ветки и структура

- Активная ветка для `priestknight`: `рыцарь-священник` (содержит также `gigaroom` и корневой `examplemod`).
- `gigaroom` также лежит в ветке `бесконечная-комната`.
- `main` — базовый шаблон + `examplemod`/Grinner + документация и `jars/`.
- История линейная: `main` → `бесконечная-комната` → `рыцарь-священник` (с отдельными docs-коммитами).
- Remote: `origin` (GitHub-репозиторий проекта).

## Сборка

Нужен JDK 21 (в `PATH` или через `JAVA_HOME`). Из корня репозитория:

```powershell
.\gradlew.bat -p priestknight build --no-daemon
.\gradlew.bat -p gigaroom build --no-daemon
.\gradlew.bat build --no-daemon
```

Готовый `priestknight` jar лежит в `priestknight/build/libs/priestknight-0.1.0.jar`.
Собранные jar для скачивания хранятся в `jars/` (обновляй их и SHA-256 в `jars/README.md` после релизных правок).

## Рабочий процесс

1. Держи изменения в правильном подпроекте (`priestknight/` или `gigaroom/`).
2. После правок собери мод и убедись, что `BUILD SUCCESSFUL`.
3. Обнови jar в `jars/` (и его размер/SHA-256 в `jars/README.md`).
4. Сделай commit в ветке `рыцарь-священник` (сообщения на английском, `feat(priestknight): ...` / `fix(priestknight): ...`).
5. Для крупных/рискованных этапов создавай git-тег-сейвпоинт:
   `git tag -a "savepoint-YYYY-MM-DD-<short-name>" -m "..."`
6. Отвечай пользователю **по-русски**, кратко: что изменено, что собрано, хеш коммита.
7. Push/pull с GitHub — только когда пользователь явно просит.
8. **Не добавляй в документацию личные данные и пути с чужого компьютера** (пути вида `C:\Users\...`,
   названия/пути профилей лаунчеров, локальные пути к JDK). Документация должна быть общей и универсальной.
9. **Не добавляй новые механики/снаряды без явной просьбы** — пользователь просит только конкретные изменения.

## Важные ограничения и грабли

### Priest Knight
- Должны оставаться **только 4 варианта**: `amethyst_priest`, `purpur_paladin`, `void_bishop`, `amethyst_spellblade`. Остальные удалены намеренно — не возвращай их.
- Базовое тело рыцаря — **2 блока** (32 px), не считая рогов/корон/ореолов/крыльев; хитбокс `0.7 × 2.0`.
- Оружие — **настоящие предметы в руке** через `ItemInHandLayer`/`ArmedModel`, не часть модели моба. Не рисуй меч/топор в текстуре/модели рыцаря.
- Рыцари атакуют **всех живых существ**, кроме других `PriestKnightEntity` (friendly fire запрещён: фильтр цели + `canAttack` + `setTarget`).
- При HP ≤ 30% рыцарь отступает за спину ближайшего союзника-рыцаря и через 200 тиков (10 с) полностью лечится (`retreating`, `retreatHealTicks` в `PriestKnightEntity`).
- Меч `amethyst_sword`: статы железного меча, 50% яд; топор `void_battleaxe` (только у `void_bishop`): статы алмазного топора, 50% яд. Шанс дропа оружия `0.0`.
- `AmethystPoisonStrike` — общий ролл яда для оружия и мобов. Мобы **не вызывают** `Item.postHurtEnemy`, поэтому яд у мобов навешивается в `PriestKnightEntity.doHurtTarget`.
- `registerGoals()` вызывается из конструктора суперкласса `Mob` **до** присваивания полей подкласса (`variant`). Нельзя обращаться к `this.variant` напрямую в `registerGoals()`, иначе NPE при спавне и загрузке сущностей.
- Эффект `priestknight:amethyst_poison`: длительность 119 тиков, урон 2.0 (1 сердце) каждые 30 тиков, замедление −30%; иконка 18×18 в `textures/mob_effect/amethyst_poison.png`.
- Оверлей яда на экране (`AmethystPoisonOverlay`): перед `GuiGraphics.blit` обязательно включать `RenderSystem.enableBlend()` + `defaultBlendFunc()`, иначе PNG рисуется непрозрачным.
- Кастомные JSON-модели оружия **не имеют parent `item/handheld`/`item/generated`**: иначе `ItemModelGenerator` перезапишет кастомные `elements`. Трансформации `display` (thirdperson/firstperson/gui/ground/fixed) заданы вручную.
- Координаты элементов модели Minecraft должны быть в диапазоне **−16…32**; выход за предел = сломанная текстура/модель в игре.
- Текстура топора 32×32 с прозрачными полями; непрозрачный контент 26×26. UV нормализуются в 0…16 делением на размер текстуры.
- Превью 4 вариантов лежат в `priestknight/variants/` (`all_variants.png`, `<id>_sheet.png`).

### Giga Room
- `gigaroom:purple_light` — невидимый блок света (15), без коллизии, триггер ловушки при касании.
- Измерение `gigaroom:void` — плоский void-биом; комнаты 7×7×7 с шагом 8, общие стены, фиолетовая палитра, бедрок по краям/полу/потолку.
- Состояние ловушек хранится в `SavedData` (`gigaroom_traps`), переживает выход из мира; смерть/выход из измерения стирают блоки.
- `RoomReplicator.fillRoom` вызывает `spawnKnights`: 0…4 случайных рыцарей `priestknight` на новую комнату через `BuiltInRegistries.ENTITY_TYPE` (без жёсткой зависимости; если мода нет — пропуск); центр комнаты остаётся свободным.
- Клиентский чёрный fade при смене измерения (`GigaRoomClient`).

### Прочее
- Файлы `ru_ru.json` / `en_us.json` в UTF-8; PowerShell `Get-Content` может показывать кракозябры — редактируй Python-скриптом или инструментом с UTF-8.
- Временные генераторы текстур/моделей могут лежать вне репозитория; если меняешь модель — проверяй границы элементов и UV.
- Теги-сейвпоинты: `savepoint-2026-12-18-void-bishop-axe`, `savepoint-2026-12-18-void-bishop-reach`, `savepoint-2026-12-18-four-knights`, `savepoint-2026-12-18-knights-rooms-ai` (полный список: `git tag -l`).
