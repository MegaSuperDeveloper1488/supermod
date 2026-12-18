# Готовые jar-файлы модов

В этой папке лежат собранные jar-файлы всех модов репозитория — их можно скачать
и сразу положить в папку `mods` профиля NeoForge (например,
`%APPDATA%\ModrinthApp\profiles\мод с керелом\mods\`).

Все моды рассчитаны на **Minecraft 1.21.1** и **NeoForge 21.1.268+** (Java 21).
Каждый jar — отдельный независимый мод, всего их можно ставить вместе.

| Файл | Mod ID | Мод | Версия | Размер | SHA-256 |
|---|---|---|---|---|---|
| `priestknight-0.1.0.jar` | `priestknight` | **Priest Knight** — 8 аметистовых рыцарей (4 ближних + 4 дальнобойных), меч, боевой топор Епископа Бездны, снаряды, эффект «Аметистовое отравление» | 0.1.0 | 312 642 Б | `c95f0ce2aae49fd6f3e27567c3da6bcf619c30090f7fbff49983bdc92514e1e3` |
| `gigaroom-0.1.0.jar` | `gigaroom` | **Giga Room** — бесконечная комната-ловушка в отдельном измерении | 0.1.0 | 26 974 Б | `4e41cfeae065c86211a3da804413f0ce26927595b51422331b23382c0bfb87b8` |
| `examplemod-1.0.0.jar` | `examplemod` | **Example Mod + Grinner** — корневой шаблон и экспериментальный моб Grinner | 1.0.0 | 5 440 960 Б | `b71f5ec5580669644c3d8399aa2df1a47787b48b8c273d364995c6739ead01ed` |

## Как установить

1. Скачай нужный jar из этой папки (на GitHub открой файл и нажми **Download raw file** / `Raw`).
2. Положи его в папку `mods` своего профиля NeoForge 1.21.1:
   `%APPDATA%\ModrinthApp\profiles\мод с керелом\mods\`.
3. Запусти игру.

## Примечания

- `priestknight-0.1.0.jar` — основной активный мод; документация: [`../docs/PRIESTKNIGHT.md`](../docs/PRIESTKNIGHT.md).
- `gigaroom-0.1.0.jar` — отдельный мод; документация: [`../docs/GIGAROOM.md`](../docs/GIGAROOM.md).
- `examplemod-1.0.0.jar` — шаблон + встроенный моб Grinner; документация: [`../docs/EXAMPLEMOD_GRINNER.md`](../docs/EXAMPLEMOD_GRINNER.md).
- Jar-файлы в этой папке обновляются вручную после сборки (`gradlew build`); при обновлении
  меняй также размер и SHA-256 в таблице выше.
