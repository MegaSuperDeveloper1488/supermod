# Priest Knight (`priestknight`)

Отдельный NeoForge-мод для Minecraft 1.21.1: восемь враждебных аметистовых рыцарей-священника
(4 ближнего боя и 4 дальнобойных мага) с собственными моделями, текстурами, звуками, оружием,
снарядами и эффектом «Аметистовое отравление».

- Mod ID: `priestknight`
- Пакет: `com.dakvas.priestknight`
- Версия: `0.1.0`
- Лицензия: `CC0-1.0`
- Проект: `priestknight/` (независимый Gradle-проект, собирается через `.\gradlew.bat -p priestknight build`)
- Jar: `priestknight/build/libs/priestknight-0.1.0.jar`
- Установка: `%APPDATA%\ModrinthApp\profiles\мод с керелом\mods\priestknight-0.1.0.jar`

## Варианты рыцарей

Все варианты описаны в `PriestKnightVariant` (id, цвета яйца призыва, пути текстур).
ID сущностей и яиц призыва:

| Вариант | Entity ID | Яйцо призыва | Оружие в руке |
|---|---|---|---|
| Аметистовый жрец | `priestknight:amethyst_priest` | `amethyst_priest_spawn_egg` | `amethyst_sword` |
| Пурпуровый паладин | `priestknight:purpur_paladin` | `purpur_paladin_spawn_egg` | `amethyst_sword` |
| Епископ Бездны | `priestknight:void_bishop` | `void_bishop_spawn_egg` | `void_battleaxe` |
| Аметистовый заклинатель | `priestknight:amethyst_spellblade` | `amethyst_spellblade_spawn_egg` | `amethyst_sword` |
| Аметистовый оракул (дальнобойный) | `priestknight:amethyst_oracle` | `amethyst_oracle_spawn_egg` | `amethyst_sword` + аметистовые заряды |
| Розовый паладин (дальнобойный) | `priestknight:rose_paladin` | `rose_paladin_spawn_egg` | `amethyst_sword` + аметистовые заряды |
| Звёздный епископ (дальнобойный) | `priestknight:star_bishop` | `star_bishop_spawn_egg` | `amethyst_sword` + аметистовые заряды |
| Призматический заклинатель (дальнобойный) | `priestknight:prism_spellblade` | `prism_spellblade_spawn_egg` | `amethyst_sword` + аметистовые заряды |

Яйца призыва — во вкладке креатива «Яйца призыва», оружие — во вкладке «Бой».
Остальные варианты и старый обычный рыцарь удалены намеренно: в моде должны оставаться только эти 8.

### Дальнобойные варианты (5–8)

`PriestKnightVariant.ranged == true`: `amethyst_oracle`, `rose_paladin`, `star_bishop`, `prism_spellblade`.
Цвета — слегка сдвинутые палитры оригинальных 4 вариантов: розово-сиреневый оракул,
розово-пурпурный паладин, сине-индиговый епископ, лазурно-белый призрачный заклинатель.

- Вместо `MeleeAttackGoal` используют `RangedAttackGoal(this, 1.15, 35, 15.0F)` — стреляют
  каждые ~35 тиков с дистанции до 15 блоков при прямой видимости.
- Снаряд: `priestknight:amethyst_bolt` (`entity/AmethystBoltEntity extends ThrowableItemProjectile`),
  рендерится как светящийся осколок аметиста (`Items.AMETHYST_SHARD`, `ThrownItemRenderer` scale 1.35,
  fullBright). Простой урон 4.0 (`mobProjectile`) без дополнительных эффектов. Замедленная
  гравитация 0.02, шлейф из `ELECTRIC_SPARK` / `WITCH`, при попадании — частицы предмета и звук.
- `performRangedAttack` берёт вектор на центр цели, добавляет компенсацию дуги `horiz * 0.12`,
  скорость `1.25 + velocity * 0.35`, неточность 2.0; проигрывает `AMETHYST_BLOCK_CHIME`,
  сыпет частицы у руки и вызывает `swing(MAIN_HAND)` для анимации каста.
- В `VariantPriestKnightModel` для `variant.ranged` руки держатся в кастовой позе, а атака —
  выброс вперёд, а не замах мечом.

### Общие характеристики (`PriestKnightEntity`)

- Здоровье 32, урон атаки 8 (базовое значение атрибута; оружие добавляет свои модификаторы), броня 6,
  скорость 0.27, дальность преследования 32, сопротивление отбрасыванию 0.35, шаг 0.6, опыт 12.
- Хитбокс `0.7 × 2.0`, высота глаз `1.72`.
- Видимое тело ровно 2 блока (32 px), не считая выступающих рогов/корон/ореолов/крыльев.
- AI: плавание, `MeleeAttackGoal` (скорость 1.15), случайная ходьба, взгляд на игрока, атака игрока.
- Оружие в основной руке — настоящий предмет (не часть модели), шанс дропа `0.0`.
- Звуки: у каждого варианта свои `ambient` / `hurt` / `death` (12 OGG в `assets/priestknight/sounds/mob/`,
  зарегистрированы в `sounds.json`), плюс ванильные аметистовые звуки на шаги/урон/смерть/удар/периодический звон.
- Епископ Бездны имеет увеличенную дальность ближней атаки: `getAttackBoundingBox()` расширяется
  на **0.4 блока** по горизонтали (`VOID_BISHOP_EXTRA_REACH`) — под длинный топор.

## Оружие

### `priestknight:amethyst_sword` — Аметистовый меч

- Класс: `AmethystSwordItem extends SwordItem`.
- Характеристики: `Tiers.IRON`, `SwordItem.createAttributes(Tiers.IRON, 3, -2.4F)` — как у ванильного
  железного меча (урон +3, итого 6 с базовым 1; скорость атаки 1.6; 250 прочности; ремонт железным слитком).
- 50% шанс наложить «Аметистовое отравление» при успешном ударе (`postHurtEnemy`).
- Текстура 16×16: `textures/item/amethyst_sword.png`.

### `priestknight:void_battleaxe` — Боевой топор бездны

- Класс: `VoidBattleaxeItem extends AxeItem`.
- Характеристики: `Tiers.DIAMOND`, `AxeItem.createAttributes(Tiers.DIAMOND, 5.0F, -3.0F)` — как у ванильного
  алмазного топора (урон 8 + базовый 1 = 9; скорость атаки 1.0; 1561 прочность; ремонт алмазом; рубка дерева/снятие коры).
- 50% шанс наложить «Аметистовое отравление» при успешном ударе.
- Большой двусторонний топор в стиле Епископа Бездны: обсидиановая рукоять с фиолетовыми обмотками,
  тёмные аметистовые клинки со светящимися рунами, кристаллические навершия. Рукоять удлинена в 2 раза.
- Текстура: `textures/item/void_battleaxe.png` — **32×32** (холст с прозрачными полями; непрозрачный
  контент занимает область 26×26 со смещением 6 px).
- Модель: `models/item/void_battleaxe.json` — кастомные `elements` с 3D-экструзией по контуру,
  масштаб 4/3 относительно стандартного предмета, заякорена на нижней части рукояти; `display`
  для GUI/земли/рамок компенсирует масштаб и центрирование.

### Общая логика яда на оружии

`AmethystPoisonStrike.tryApplyPoison(target, attacker)` — единый ролл 50% для меча, топора и ударов рыцарей.
При срабатывании вешает `MobEffectInstance(AMETHYST_POISON, DURATION=119, 0)` и проигрывает
`AMETHYST_CLUSTER_HIT`.

## Эффект `priestknight:amethyst_poison` — Аметистовое отравление

Класс: `effect/AmethystPoisonEffect`.

- Категория `HARMFUL`, цвет `0xB46BFF`.
- Длительность при наложении: **119 тиков** (~6 с).
- Урон: каждые **30 тиков** (1.5 с) — `2.0F` (1 сердце) магического урона
  (`entity.damageSources().magic()`). Из-за порядка тиков за 119 тиков успевает пройти 3 тика урона.
- Замедление: модификатор `Attributes.MOVEMENT_SPEED` `-0.30` (`ADD_MULTIPLIED_BASE`),
  id `priestknight:effect.amethyst_poison_slow`.
- Частицы при тике: `ParticleTypes.WITCH` + `ParticleTypes.ELECTRIC_SPARK`.
- Иконка эффекта: `textures/mob_effect/amethyst_poison.png` (18×18, кластер аметиста с каплями яда;
  атлас `mob_effects` подхватываетnamespace мода автоматически).
- Экранный эффект для локального игрока: `client/AmethystPoisonOverlay` на `RenderGuiEvent.Post`:
  пульсирующий фиолетовый тинт, растянутая кристаллическая виньетка
  `textures/misc/amethyst_poison_overlay.png` и мерцающие искры по краям.
  Важно: у `GuiGraphics.blit` нет авто-блендинга — используется `RenderSystem.enableBlend()` +
  `RenderSystem.defaultBlendFunc()`. Оверлей должен оставаться полупрозрачным.
- Мобы не вызывают `Item.postHurtEnemy`, поэтому `PriestKnightEntity.doHurtTarget` сам вызывает
  `AmethystPoisonStrike.tryApplyPoison` при успешной атаке.

## Клиент и модели

- `client/PriestKnightClient` — регистрация layer definitions и рендереров для всех 4 вариантов.
- `client/VariantPriestKnightModel` — общая процедурная модель/анимации (ArmedModel, ореол, крылья, свечение;
  для дальнобойных — кастовая поза рук).
- `client/VariantModelBoxes` — сгенерированные боксы/UV для каждого варианта; при изменении геометрии
  помни про z-fighting: не допускай совпадающих граней, используй небольшие смещения.
- `client/VariantPriestKnightRenderer` — слой свечения (`_glow.png`) + `ItemInHandLayer` для оружия.
- Текстуры сущностей: `textures/entity/<variant>.png` и `<variant>_glow.png` (256×256, генерируются
  процедурно, UV совпадают с `VariantModelBoxes`).
- Превью-листы: `priestknight/variants/` (`all_variants.png`, `<variant>_sheet.png`, `textures/`).

### Кастомные модели оружия — правила

1. Модели оружия **не наследуют** `minecraft:item/handheld` или `item/generated`: если корнем является
   `builtin/generated`, `ItemModelGenerator` перегенерирует `elements` из `layer0` и выкинет кастомную геометрию.
2. Поэтому `elements` и `display` (thirdperson, firstperson, gui, ground, fixed) прописаны в JSON вручную,
   `textures` содержит `layer0` и `particle`, `gui_light: "front"`.
3. Геометрия — набор `elements`-коробок/плоскостей: основная лицевая/тыльная плоскость + боковые грани
   по контуру непрозрачных пикселей (как ванильный `ItemModelGenerator`, толщина `z = 7.5…8.5`).
4. Координаты `from`/`to` всех элементов обязаны быть в пределах **−16…32** по каждой оси.
   Выход за предел (например, из-за прозрачных полей большой текстуры) ломает модель в игре.
5. UV задаются в пространстве **0…16** независимо от размера PNG: для текстуры 32 px координаты
   пикселей умножаются на `16 / 32 = 0.5`.
6. Масштаб и точка хвата: геометрия масштабируется (для меча и топора `K = 4/3`) вокруг выбранной
   точки хвата на рукояти, которая отображается в стандартную точку хвата `(2.2, 13.3)` (в координатах
   текстуры 16×16). Для GUI/земли/рамок масштаб и сдвиг компенсируются, чтобы иконка оставалась
   центрированной и влезала в слот.
7. После изменения модели проверяй JSON и границы элементов скриптом; сборка Gradle не валидирует
   ассеты.

## Структура исходников

```
priestknight/
  build.gradle, gradle.properties, settings.gradle
  variants/                      # превью и README вариантов
  src/main/java/com/dakvas/priestknight/
    PriestKnightMod.java         # регистрации: сущности, яйца, предметы, звуки, эффект, вкладки
    PriestKnightVariant.java     # enum 4 вариантов (id, цвета яиц, пути текстур)
    entity/PriestKnightEntity.java
    entity/AmethystBoltEntity.java
    item/AmethystSwordItem.java
    item/VoidBattleaxeItem.java
    item/AmethystPoisonStrike.java
    effect/AmethystPoisonEffect.java
    client/PriestKnightClient.java
    client/VariantPriestKnightModel.java
    client/VariantModelBoxes.java
    client/VariantPriestKnightRenderer.java
    client/AmethystPoisonOverlay.java
  src/main/resources/assets/priestknight/
    lang/ru_ru.json, en_us.json
    models/item/*.json (меч, топор, яйца)
    textures/entity/, textures/item/, textures/misc/, textures/mob_effect/
    sounds/mob/*.ogg, sounds.json
  src/main/templates/META-INF/neoforge.mods.toml
```

## Как менять и собирать

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
$env:PATH = "$env:JAVA_HOME\bin;" + $env:PATH
Set-Location "C:\Users\dakva\Documents\supermod"
.\gradlew.bat -p priestknight build --no-daemon
Copy-Item "priestknight\build\libs\priestknight-0.1.0.jar" `
  "$env:APPDATA\ModrinthApp\profiles\мод с керелом\mods\priestknight-0.1.0.jar" -Force
```

Текущие сейвпоинты ветки: `savepoint-2026-12-18-void-bishop-axe`, `savepoint-2026-12-18-void-bishop-reach`,
`savepoint-2026-12-18-before-ranged-knights`, `savepoint-2026-12-18-ranged-knights`,
`savepoint-2026-12-18-ranged-fix`.
