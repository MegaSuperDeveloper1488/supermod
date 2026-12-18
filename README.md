# supermod — моды для Minecraft 1.21.1 (NeoForge)

Репозиторий с несколькими отдельными модами для **Minecraft 1.21.1 / NeoForge 21.1.268**.
Каждый мод — отдельный Gradle-проект и отдельный jar-файл.

> Агентам и разработчикам: быстрый старт и правила работы — в [`AGENTS.md`](AGENTS.md).
> Подробная документация по модам — в папке [`docs/`](docs/).

## Моды и ветки

| Мод | Mod ID | Исходники | Ветка | Jar | Статус |
|---|---|---|---|---|---|
| **Priest Knight** | `priestknight` | `priestknight/` | `рыцарь-священник` | `priestknight-0.1.0.jar` | активный (4 аметистовых рыцаря; спавн в Giga Room; атака всех мобов, отступление и лечение) |
| **Giga Room** | `gigaroom` | `gigaroom/` | `бесконечная-комната` (и `рыцарь-священник`) | `gigaroom-0.1.0.jar` | готовый отдельный мод |
| **Example Mod + Grinner** | `examplemod` | корень репозитория (`src/`) | `main` (и все ветки) | `examplemod-1.0.0.jar` | шаблон/экспериментальный |

Ветка `рыцарь-священник` содержит `priestknight`, унаследованный `gigaroom` и корневой `examplemod`.
Ветка `main` — базовый шаблон NeoForge MDK с примером и мобом Grinner.
Ветка `бесконечная-комната` — отдельная ветка с модом Giga Room.

## Скачать готовые jar-файлы

Готовые собранные моды лежат в папке [`jars/`](jars/):

| Файл | Мод |
|---|---|
| [`jars/priestknight-0.1.0.jar`](jars/priestknight-0.1.0.jar) | Priest Knight |
| [`jars/gigaroom-0.1.0.jar`](jars/gigaroom-0.1.0.jar) | Giga Room |
| [`jars/examplemod-1.0.0.jar`](jars/examplemod-1.0.0.jar) | Example Mod + Grinner |

Скачай нужный файл (на GitHub — **Download raw file**) и положи его в папку `mods` своего
профиля NeoForge 1.21.1. Размеры, SHA-256 и примечания — в [`jars/README.md`](jars/README.md).

## Документация

- [`docs/PRIESTKNIGHT.md`](docs/PRIESTKNIGHT.md) — рыцари-священники, оружие, яд, модели, звуки.
- [`docs/GIGAROOM.md`](docs/GIGAROOM.md) — бесконечная комната-ловушка, измерение, генерация комнат, сохранение.
- [`docs/EXAMPLEMOD_GRINNER.md`](docs/EXAMPLEMOD_GRINNER.md) — корневой шаблон и моб Grinner.
- `priestknight/variants/README.md` — превью четырёх вариантов рыцарей (в ветке `рыцарь-священник`).

## Сборка

Нужен **JDK 21** (должен быть доступен в `PATH` или задан `JAVA_HOME`). Из корня репозитория:

```powershell
# Priest Knight
.\gradlew.bat -p priestknight build --no-daemon
# -> priestknight/build/libs/priestknight-0.1.0.jar

# Giga Room
.\gradlew.bat -p gigaroom build --no-daemon
# -> gigaroom/build/libs/gigaroom-0.1.0.jar

# Корневой examplemod + Grinner
.\gradlew.bat build --no-daemon
```

Собранный jar кладётся в папку `mods` нужного профиля NeoForge 1.21.1.
Не смешивай jar-файлы модов между собой: `gigaroom` и `examplemod` — отдельные моды,
не часть `priestknight`.

## Точки сохранения

В git есть аннотированные теги-сейвпоинты (полный список: `git tag -l`), в том числе:

- `savepoint-2026-12-18-void-bishop-axe`
- `savepoint-2026-12-18-void-bishop-reach`
- `savepoint-2026-12-18-four-knights`
- `savepoint-2026-12-18-knights-rooms-ai`

Откат: `git checkout <тег>` (или `git reset --hard <тег>` в рабочей ветке).

## Технологический стек

- Minecraft `1.21.1`, NeoForge `21.1.268`
- ModDevGradle `2.0.150`, Gradle wrapper `9.2.1`, Java 21
- Маппинги: official Mojang + Parchment `2024.11.17`
- Клиентские ассеты: собственные текстуры/модели/звуки, `ru_ru.json` и `en_us.json`
- CI: `.github/workflows/build.yml` (собирает только корневой проект `./gradlew build`)

## Лицензия

Код модов `priestknight` и `gigaroom` — `CC0-1.0` (см. `gradle.properties` каждого проекта).
Шаблон NeoForge MDK распространяется по `TEMPLATE_LICENSE.txt`.
