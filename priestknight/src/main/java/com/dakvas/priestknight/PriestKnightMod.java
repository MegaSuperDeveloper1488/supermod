package com.dakvas.priestknight;

import com.dakvas.priestknight.effect.AmethystPoisonEffect;
import com.dakvas.priestknight.entity.AmethystBoltEntity;
import com.dakvas.priestknight.entity.PriestKnightEntity;
import com.dakvas.priestknight.item.AmethystSwordItem;
import com.dakvas.priestknight.item.VoidBattleaxeItem;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumMap;
import java.util.Map;

/**
 * Amethyst Priest Knights — eight hostile purple/amethyst magic knights:
 * four melee variants and four ranged casters with shifted palettes.
 * Each variant has its own entity type, spawn egg, model, textures and sounds.
 */
@Mod(PriestKnightMod.MOD_ID)
public class PriestKnightMod {
	public static final String MOD_ID = "priestknight";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final DeferredRegister<EntityType<?>> ENTITIES =
			DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
	public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
			DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);
	public static final DeferredRegister<MobEffect> MOB_EFFECTS =
			DeferredRegister.create(Registries.MOB_EFFECT, MOD_ID);

	public static final Map<PriestKnightVariant, DeferredHolder<EntityType<?>, EntityType<PriestKnightEntity>>> ENTITY_TYPES =
			new EnumMap<>(PriestKnightVariant.class);
	public static final Map<PriestKnightVariant, DeferredItem<Item>> SPAWN_EGGS =
			new EnumMap<>(PriestKnightVariant.class);
	public static final Map<PriestKnightVariant, DeferredHolder<SoundEvent, SoundEvent>> AMBIENT_SOUNDS =
			new EnumMap<>(PriestKnightVariant.class);
	public static final Map<PriestKnightVariant, DeferredHolder<SoundEvent, SoundEvent>> HURT_SOUNDS =
			new EnumMap<>(PriestKnightVariant.class);
	public static final Map<PriestKnightVariant, DeferredHolder<SoundEvent, SoundEvent>> DEATH_SOUNDS =
			new EnumMap<>(PriestKnightVariant.class);

	/** Amethyst sword: custom look, exactly the same stats as a vanilla iron sword. */
	public static final DeferredItem<AmethystSwordItem> AMETHYST_SWORD = ITEMS.register("amethyst_sword",
			() -> new AmethystSwordItem(Tiers.IRON, new Item.Properties()
					.attributes(AmethystSwordItem.createAttributes(Tiers.IRON, 3, -2.4F))));

	/** Void battleaxe: big double-bladed axe, exactly the same stats as a vanilla diamond axe. */
	public static final DeferredItem<VoidBattleaxeItem> VOID_BATTLEAXE = ITEMS.register("void_battleaxe",
			() -> new VoidBattleaxeItem(Tiers.DIAMOND, new Item.Properties()
					.attributes(AxeItem.createAttributes(Tiers.DIAMOND, 5.0F, -3.0F))));

	/** Amethyst Poison: 1 heart damage every 1.5s + movement slow + screen effect. */
	public static final DeferredHolder<MobEffect, AmethystPoisonEffect> AMETHYST_POISON =
			MOB_EFFECTS.register("amethyst_poison", AmethystPoisonEffect::new);

	/** Projectile fired by the four ranged knight variants. */
	public static final DeferredHolder<EntityType<?>, EntityType<AmethystBoltEntity>> AMETHYST_BOLT =
			ENTITIES.register("amethyst_bolt", () -> EntityType.Builder
					.<AmethystBoltEntity>of(AmethystBoltEntity::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(6)
					.updateInterval(10)
					.build("amethyst_bolt"));

	static {
		for (PriestKnightVariant variant : PriestKnightVariant.values()) {
			DeferredHolder<EntityType<?>, EntityType<PriestKnightEntity>> entityType = ENTITIES.register(
					variant.id, () -> EntityType.Builder
							.of(PriestKnightEntity.factory(variant), MobCategory.MONSTER)
							.sized(0.7F, 2.0F)
							.eyeHeight(1.72F)
							.clientTrackingRange(10)
							.build(variant.id));
			ENTITY_TYPES.put(variant, entityType);
			SPAWN_EGGS.put(variant, ITEMS.register(variant.spawnEggId(), () -> new DeferredSpawnEggItem(
					entityType, variant.eggPrimary, variant.eggSecondary, new Item.Properties())));
			AMBIENT_SOUNDS.put(variant, sound("mob." + variant.id + ".ambient"));
			HURT_SOUNDS.put(variant, sound("mob." + variant.id + ".hurt"));
			DEATH_SOUNDS.put(variant, sound("mob." + variant.id + ".death"));
		}
	}

	private static DeferredHolder<SoundEvent, SoundEvent> sound(String path) {
		return SOUND_EVENTS.register(path, () -> SoundEvent.createVariableRangeEvent(
				ResourceLocation.fromNamespaceAndPath(MOD_ID, path)));
	}

	public PriestKnightMod(IEventBus modEventBus) {
		ENTITIES.register(modEventBus);
		ITEMS.register(modEventBus);
		SOUND_EVENTS.register(modEventBus);
		MOB_EFFECTS.register(modEventBus);

		modEventBus.addListener((EntityAttributeCreationEvent event) -> {
			for (DeferredHolder<EntityType<?>, EntityType<PriestKnightEntity>> holder : ENTITY_TYPES.values()) {
				event.put(holder.get(), PriestKnightEntity.createAttributes().build());
			}
		});

		modEventBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
			if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
				for (DeferredItem<Item> egg : SPAWN_EGGS.values()) {
					event.accept(egg.get());
				}
			}
			if (event.getTabKey() == CreativeModeTabs.COMBAT) {
				event.accept(AMETHYST_SWORD.get());
				event.accept(VOID_BATTLEAXE.get());
			}
		});

		LOGGER.info("Amethyst Priest Knights loaded — eight deep-voiced crystal knights (4 melee, 4 ranged)");
	}
}
