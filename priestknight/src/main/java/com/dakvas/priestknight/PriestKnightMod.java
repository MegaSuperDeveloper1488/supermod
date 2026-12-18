package com.dakvas.priestknight;

import com.dakvas.priestknight.entity.PriestKnightEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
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
 * Priest Knight — hostile quartz/calcite armoured knight with an iron sword.
 * Contains the original knight plus five visual variants, each with its own
 * entity type and spawn egg for in-game evaluation.
 */
@Mod(PriestKnightMod.MOD_ID)
public class PriestKnightMod {
	public static final String MOD_ID = "priestknight";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final DeferredRegister<EntityType<?>> ENTITIES =
			DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

	public static final Map<PriestKnightVariant, DeferredHolder<EntityType<?>, EntityType<PriestKnightEntity>>> ENTITY_TYPES =
			new EnumMap<>(PriestKnightVariant.class);
	public static final Map<PriestKnightVariant, DeferredItem<Item>> SPAWN_EGGS =
			new EnumMap<>(PriestKnightVariant.class);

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
		}
	}

	public PriestKnightMod(IEventBus modEventBus) {
		ENTITIES.register(modEventBus);
		ITEMS.register(modEventBus);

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
		});

		LOGGER.info("Priest Knight loaded — quartz, calcite and five blessed variants");
	}
}
