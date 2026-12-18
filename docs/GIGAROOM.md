# Giga Room (`gigaroom`)

Отдельный NeoForge-мод для Minecraft 1.21.1: бесконечная комната-ловушка в пустом измерении.

- Mod ID: `gigaroom`
- Пакет: `com.dakvas.gigaroom`
- Версия: `0.1.0`
- Лицензия: `CC0-1.0`
- Проект: `gigaroom/` (независимый Gradle-проект; `.\gradlew.bat -p gigaroom build`)
- Ветка-источник: `бесконечная-комната` (также присутствует в `рыцарь-священник`)
- Jar: `gigaroom/build/libs/gigaroom-0.1.0.jar`
- Установка: `%APPDATA%\ModrinthApp\profiles\мод с керелом\mods\gigaroom-0.1.0.jar`

## Суть мода

1. Игрок касается блока `gigaroom:purple_light` («Фиолетовый свет» / “Purple Light”).
2. В конце тика уровня (`LevelTickEvent.Post`) его телепортирует в измерение `gigaroom:void`
   в комнату 7×7×7.
3. Вокруг комнаты в пустоте бесконечно достраиваются соседние комнаты, пока игрок прокапывает стены.
4. Выбраться можно только смертью (или выходом из измерения); при этом все сгенерированные блоки стираются в воздух.
   Выход из мира ловушку не удаляет — при возврате игрок продолжит в той же комнате.

## Блок `gigaroom:purple_light`

- Класс `block/PurpleLightBlock` (наследник `Block`).
- Невидимый/неосязаемый (`noCollission`, `noOcclusion`, `noLootTable`, `replaceable`), световой уровень 15,
  не блокирует обзор/спавн, без частиц разрушения, `pushReaction = DESTROY`.
- `strength(-1.0F, 3600000.8F)` — как бедрок, не ломается выживанием.
- В `entityInside` для серверного игрока вызывает `RoomReplicator.queueActivation(player)`.
- Для тестирования/выбора имеет модель тонкой фиолетовой рамки и полный кубический `getShape`, но коллизии нет.
- Предмет `gigaroom:purple_light` добавляется во вкладку «Строительные блоки».

## Измерение `gigaroom:void`

Файл `data/gigaroom/dimension/void.json`:
- тип `minecraft:overworld`;
- плоский генератор `minecraft:flat`, биом `minecraft:the_void`, без фич/озёр/структур, один слой воздуха.

## Генерация комнат (`room/RoomReplicator`)

Ключевые константы:
- `ROOM_SIZE = 7` — внутренний объём комнаты 7×7×7.
- `PITCH = 8` — шаг сетки: комната 7 + общая стена 1 блок.
- `SHELL_MIN = -1`, `SHELL_MAX = 7` — оболочка вокруг интерьера (стены/пол/потолок).
- `AHEAD_RADIUS = 2` — радиус упреждающей генерации по манхэттенскому расстоянию (шар радиуса 2 = 25 комнат).
- `TRAPS` — активные ловушки по UUID игрока (`ConcurrentHashMap`), `PENDING_ACTIVATIONS` — очередь активаций.

### Активация

- `queueActivation` игнорирует spectator, уже сидящих в ловушке и игроков в `gigaroom:void`.
- `activate` берёт позицию ног игрока, вычисляет `baseX/baseZ` (центр комнаты) и `baseY` (с ограничением по высоте мира),
  телепортирует в центр комнаты в `gigaroom:void`, создаёт `Trap`, генерирует шар комнат радиуса 2 (`addBall`),
  сохраняет состояние.
- Если телепорт не удался — ловушка отменяется с предупреждением в лог.

### Геометрия и материалы

- Каждая комната заполняется в координатах `base + cell * 8`, оболочка `dx,dy,dz ∈ [-1..7]`.
- Внутри (`0..6`) — воздух.
- Пол и потолок на границах высоты мира (`minBuildHeight`, `maxBuildHeight - 1`) — бедрок.
- Оболочка (`shellState`):
  - рёбра/углы (2+ граничные оси) — бедрок;
  - грань, смотрящая на уже сгенерированную соседнюю комнату, — случайный фиолетовый блок из палитры
    (детерминированный хеш от координат, без шерсти):
    `PURPUR_BLOCK`, `PURPUR_PILLAR`, `AMETHYST_BLOCK`, `PURPLE_CONCRETE`, `PURPLE_TERRACOTTA`,
    `PURPLE_GLAZED_TERRACOTTA`, `CRYING_OBSIDIAN` с весами `4, 3, 3, 2, 2, 1, 1`;
  - грань в несгенерированное пространство — бедрок.
- Старые комнаты никогда не перезаписываются; единственное разрешённое изменение — превращение
  фронтового бедрока в стену из палитры, когда за ним появляется новая комната (`firstTime`/`generated`).
- В каждой комнате детерминированно (по seed от координат) ставится 1–3 факела: напольные или настенные
  (`WALL_TORCH` с корректным `FACING`); в стартовой комнате клетка спавна игрока остаётся свободной.

### Расширение при копании

- Слушатель `BlockEvent.BreakEvent` (не отменённый, серверный игрок, измерение `void`).
- `expandRooms` находит комнаты, граничащие с разрушенным блоком (сам блок, 6 соседей, позиция игрока),
  и для каждой уже существующей комнаты добавляет недостающие клетки шара радиуса 2.
- Генерация новых комнат идёт синхронно в том же тике; общие стены между новыми комнатами сразу
  заполняются палитрой, а не бедроком.

### Сохранение и очистка

- `TrapSavedData extends SavedData` (ключ `gigaroom_traps`, файл `world/data/gigaroom_traps.dat`)
  хранит базу ловушки и набор сгенерированных клеток комнат.
- `ServerStartedEvent` восстанавливает ловушки из `SavedData` и пересобирает множество `generated`
  (блоки уже сохранены в уровне).
- `PlayerLoggedOutEvent` сохраняет ловушку; при повторном входе игрок остаётся в своей комнате.
- `LivingDeathEvent` (серверный игрок) очищает ловушку: удаляет запись и стирает все сгенерированные блоки в воздух.
- `LevelTickEvent.Post` также очищает ловушку онлайн-игрока, который больше не находится в измерении `void`
  (например, вышел/телепортировался).
- `ServerStoppedEvent` очищает in-memory карты.

### Клиент (`client/GigaRoomClient`)

- При смене измерения (`ClientTickEvent.Post`) запускает чёрный fade на 30 тиков (`RenderGuiEvent.Post`),
  плавно убирающийся после входа в комнату или выхода из неё.

## Структура исходников

```
gigaroom/
  build.gradle, gradle.properties, settings.gradle
  src/main/java/com/dakvas/gigaroom/
    GigaRoomMod.java
    block/PurpleLightBlock.java
    room/RoomReplicator.java
    client/GigaRoomClient.java
  src/main/resources/
    assets/gigaroom/... (blockstates, models, textures, lang en_us/ru_ru)
    data/gigaroom/dimension/void.json
  src/main/templates/META-INF/neoforge.mods.toml
```

## Сборка

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
$env:PATH = "$env:JAVA_HOME\bin;" + $env:PATH
Set-Location "C:\Users\dakva\Documents\supermod"
.\gradlew.bat -p gigaroom build --no-daemon
# gigaroom/build/libs/gigaroom-0.1.0.jar -> профиль Modrinth "мод с керелом"
```
