# AGENTS.md — инструкция для AI-агентов

Краткая шпаргалка, чтобы сразу понять проект и не сломать чужие изменения.

## Что это

Репозиторий `supermod` (GitHub: `MegaSuperDeveloper1488/supermod`) содержит **несколько отдельных
NeoForge-модов для Minecraft 1.21.1** в одном репозитории. Каждый мод — отдельный Gradle-проект
и отдельный jar в профиле Modrinth `мод с керелом`.

Подробности:
- [`README.md`](README.md) — обзор, ветки, сборка.
- [`docs/PRIESTKNIGHT.md`](docs/PRIESTKNIGHT.md) — активный мод `priestknight`.
- [`docs/GIGAROOM.md`](docs/GIGAROOM.md) — мод `gigaroom`.
- [`docs/EXAMPLEMOD_GRINNER.md`](docs/EXAMPLEMOD_GRINNER.md) — корневой шаблон и Grinner.

## Где работать

- Рабочая папка: `C:\Users\dakva\Documents\supermod`
- Активная ветка по умолчанию для `priestknight`: `рыцарь-священник` (содержит также `gigaroom` и корневой `examplemod`).
- `gigaroom` также лежит в ветке `бесконечная-комната`.
- `main` — базовый шаблон + `examplemod`/Grinner.
- История линейная: `main` → `бесконечная-комната` → `рыцарь-священник`.
- Remote: `origin https://github.com/MegaSuperDeveloper1488/supermod.git`

## Сборка (Windows / PowerShell)

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
$env:PATH = "$env:JAVA_HOME\bin;" + $env:PATH
Set-Location "C:\Users\dakva\Documents\supermod"

.\gradlew.bat -p priestknight build --no-daemon
.\gradlew.bat -p gigaroom build --no-daemon
.\gradlew.bat build --no-daemon
```

Установка `priestknight` в профиль:

```powershell
$src = "C:\Users\dakva\Documents\supermod\priestknight\build\libs\priestknight-0.1.0.jar"
$mods = "$env:APPDATA\ModrinthApp\profiles\мод с керелом\mods"
Copy-Item $src -Destination (Join-Path $mods "priestknight-0.1.0.jar") -Force
```

Никогда не заменяй `gigaroom-0.1.0.jar` или `examplemod-1.0.0.jar` при обновлении `priestknight`.

## Рабочий процесс (так делали до тебя)

1. Держи изменения в правильном подпроекте (`priestknight/` или `gigaroom/`).
2. После правок собери мод и убедись, что `BUILD SUCCESSFUL`.
3. Скопируй свежий jar в профиль `мод с керелом` и проверь размер/хеш.
4. Сделай локальный commit в ветке `рыцарь-священник` (сообщения на английском, `feat(priestknight): ...` / `fix(priestknight): ...`).
5. Для крупных/рискованных этапов создавай git-тег-сейвпоинт:
   `git tag -a "savepoint-YYYY-MM-DD-<short-name>" -m "..."`
6. Готовые jar-файлы для скачивания лежат в `jars/` (обновляй их и SHA-256 в `jars/README.md` после изменений кода).
7. Отвечай пользователю **по-русски**, кратко: что изменено, что собрано/установлено, хеш коммита.
8. Push/pull с GitHub — только когда пользователь явно просит (документация и `jars/` запушены в `main` и `рыцарь-священник`).

## Важные ограничения и грабли

### Priest Knight
- Должны оставаться **только 8 вариантов**: 4 ближних (`amethyst_priest`, `purpur_paladin`, `void_bishop`, `amethyst_spellblade`) и 4 дальнобойных (`amethyst_oracle`, `rose_paladin`, `star_bishop`, `prism_spellblade`). Остальные удалены намеренно — не возвращай их.
- Базовое тело рыцаря — **2 блока** (32 px), не считая рогов/корон/ореолов/крыльев; хитбокс `0.7 × 2.0`.
- Оружие — **настоящие предметы в руке** через `ItemInHandLayer`/`ArmedModel`, не часть модели моба. Не рисуй меч/топор в текстуре/модели рыцаря.
- Меч `amethyst_sword`: статы железного меча, 50% яд; топор `void_battleaxe` (только у `void_bishop`): статы алмазного топора, 50% яд. Шанс дропа оружия `0.0`.
- `AmethystPoisonStrike` — общий ролл яда для оружия и мобов. Мобы **не вызывают** `Item.postHurtEnemy`, поэтому яд у мобов навешивается в `PriestKnightEntity.doHurtTarget`.
- Дальнобойные варианты (`PriestKnightVariant.ranged`) используют `RangedAttackGoal` и стреляют снарядом `priestknight:amethyst_bolt` (`AmethystBoltEntity`, 4.0 урона, без доп. эффектов). Рендерер — `ThrownItemRenderer` (осколок аметиста). При изменении дальнобойного ИИ правь `PriestKnightEntity.registerGoals/performRangedAttack`.
- Эффект `priestknight:amethyst_poison`: длительность 119 тиков, урон 2.0 (1 сердце) каждые 30 тиков, замедление −30%; иконка 18×18 в `textures/mob_effect/amethyst_poison.png`.
- Оверлей яда на экране (`AmethystPoisonOverlay`): перед `GuiGraphics.blit` обязательно включать `RenderSystem.enableBlend()` + `defaultBlendFunc()`, иначе PNG рисуется непрозрачным.
- Кастомные JSON-модели оружия **не имеют parent `item/handheld`/`item/generated`**: иначе `ItemModelGenerator` перезапишет кастомные `elements`. Трансформации `display` (thirdperson/firstperson/gui/ground/fixed) заданы вручную.
- Координаты элементов модели Minecraft должны быть в диапазоне **−16…32**; выход за предел = сломанная текстура/модель в игре.
- Текстура топора 32×32 с прозрачными полями; непрозрачный контент 26×26. UV нормализуются в 0…16 делением на размер текстуры.
- Вариантные превью и README лежат в `priestknight/variants/`.

### Giga Room
- `gigaroom:purple_light` — невидимый блок света (15), без коллизии, триггер ловушки при касании.
- Измерение `gigaroom:void` — плоский void-биом; комнаты 7×7×7 с шагом 8, общие стены, фиолетовая палитра, бедрок по краям/полу/потолку.
- Состояние ловушек хранится в `SavedData` (`gigaroom_traps`), переживает выход из мира; смерть/выход из измерения стирают блоки.
- Клиентский чёрный fade при смене измерения (`GigaRoomClient`).

### Прочее
- Файлы `ru_ru.json` / `en_us.json` в UTF-8; PowerShell `Get-Content` может показывать кракозябры — редактируй Python-скриптом или инструментом с UTF-8.
- Превью всех 8 вариантов: `priestknight/variants/` (`all_variants.png`, `<id>_sheet.png`); генераторы текстур/боксов лежат во временных скриптах `make_variants.py` / `gen_java_boxes.py` (папка `%TEMP%\opencode`, в репозиторий не входят).
- Временные генераторы текстур/моделей раньше лежали в `%TEMP%\opencode`; в репозиторий они не входят. Если меняешь модель — проверяй границы элементов и UV.
- Теги-сейвпоинты: `savepoint-2026-12-18-void-bishop-axe`, `savepoint-2026-12-18-void-bishop-reach`, `savepoint-2026-12-18-before-ranged-knights`, `savepoint-2026-12-18-ranged-knights`, `savepoint-2026-12-18-ranged-fix`.
- Важно: `registerGoals()` вызывается из конструктора суперкласса `Mob` до присваивания полей подкласса (`variant`). Нельзя обращаться к `this.variant` напрямую в `registerGoals()` — только через null-safe проверку/ленивые `canUse()`, иначе NPE при спавне и загрузке сущностей.
