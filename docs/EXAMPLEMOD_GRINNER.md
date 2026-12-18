# Example Mod + Grinner (корневой проект)

Корневой Gradle-проект репозитория — базовый NeoForge MDK-шаблон (`examplemod`) с добавленным
экспериментальным мобом **Grinner**. Собирается в `build/libs/examplemod-1.0.0.jar` и установлен
в профиль Modrinth как `examplemod-1.0.0.jar`.

- Mod ID: `examplemod` (`gradle.properties`, `ExampleMod.MODID`)
- Пакеты: `com.example.examplemod`, `com.example.grinner`
- Лицензия: шаблон NeoForge MDK (`TEMPLATE_LICENSE.txt`)
- Ветка: `main` (файлы также присутствуют во всех остальных ветках)
- CI: `.github/workflows/build.yml` собирает именно этот корневой проект (`./gradlew build`)

## Example Mod (шаблон)

- `ExampleMod.java` — пример регистрации блока `examplemod:example_block`, еды `examplemod:example_item`,
  креативной вкладки `examplemod:example_tab`, конфига `Config.SPEC`; в конструкторе также вызывается
  `GrinnerMod.register(modEventBus)`.
- `ExampleModClient.java` — клиентская часть шаблона.
- `Config.java` — пример конфигурации NeoForge.
- Ресурсы: `assets/examplemod/lang/en_us.json`, `templates/META-INF/neoforge.mods.toml`.

## Grinner (`com.example.grinner`)

Встроенный в тот же мод (`examplemod`) враждебный моб-эксперимент:

- Entity ID: `grinner`, яйцо призыва `grinner:grinner_spawn_egg` (цвета `0x4a382a`, `0xe8dcc0`).
- Хитбокс: `0.8 × 2.95` в стойке (глаза 2.7) и `0.8 × 1.4` (глаза 1.2) в состояниях DROP/CHASE/ATTACK/RISE.
- Атрибуты: 80 HP, скорость 0.25, урон 12, follow range 32, сопротивление отбрасыванию 0.6, шаг 1.0, опыт 30.
- Состояния (`ENTITY DATA STATE`): `STAND`, `ROAR`, `DROP`, `CHASE`, `ATTACK`, `RISE`.
  - `ROAR` (60 тиков) → `DROP` (14 тиков) → `CHASE`;
  - в `CHASE` преследует цель, в радиусе 2.4 с прямой видимостью переходит в `ATTACK` (кулдаун 24 тика);
  - `ATTACK` на 6-м тике наносит урон в радиусе 2.8; длится 14 тиков;
  - если цель потеряна >80 тиков и есть место встать — `RISE` (20 тиков) → `STAND`.
- Удар накладывает: `MOVEMENT_SLOWDOWN` 60 тиков II, `DARKNESS` 120 тиков, `CONFUSION` 140 тиков, `WEAKNESS` 100 тиков.
- Естественный спавн: `ON_GROUND`, `MOTION_BLOCKING_NO_LEAVES`, под землёй (`y < 50`, без неба), шанс 1/3,
  не ближе 64 блоков к другому Grinner.
- Кастомная модель/анимации: `assets/grinner/geo/model.bin` (бинарный формат скиннинга/мешей, парсится `GrinnerModel`),
  `assets/grinner/geo/anims.json` (клипы `idle`, `walk`, `run`, `roar`, `drop`, `rise`, `attack`),
  текстура `textures/entity/grinner.png`. Рендерер `GrinnerRenderer` рисует `entityCutoutNoCull`, эмиссивные глаза
  (`RenderType.eyes`), поворот головы и затухание между состояниями.
- Звуки: `chase`, `exhale`, `growl1`, `growl2`, `hurt1`, `hurt2`, `roar`, `steps` (в `assets/grinner/sounds/`,
  зарегистрированы в `sounds.json`; ambient/roar/chase/hurt/death — в `GrinnerMod`).
- Лут и спавн: `data/grinner/loot_table/entities/grinner.json`, `data/grinner/neoforge/biome_modifier/spawn.json`.

> Это старая/экспериментальная часть репозитория; активная разработка идёт в `priestknight`
> (и ранее в `gigaroom`). Не ломай корневой шаблон при работе с подпроектами.
