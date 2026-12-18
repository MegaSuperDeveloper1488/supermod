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

/**
 * Priest Knight — hostile quartz/calcite armoured knight with an iron sword.
 * Separate mod jar; for now contains only the mob and its spawn egg.
 */
@Mod(PriestKnightMod.MOD_ID)
public class PriestKnightMod {
	public static final String MOD_ID = "priestknight";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final DeferredRegister<EntityType<?>> ENTITIES =
			DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

	public static final DeferredHolder<EntityType<?>, EntityType<PriestKnightEntity>> PRIEST_KNIGHT =
			ENTITIES.register("priest_knight", () -> EntityType.Builder
					.of(PriestKnightEntity::new, MobCategory.MONSTER)
					.sized(0.7F, 2.0F)
					.eyeHeight(1.72F)
					.clientTrackingRange(10)
					.build("priest_knight"));

	public static final DeferredItem<Item> PRIEST_KNIGHT_SPAWN_EGG =
			ITEMS.register("priest_knight_spawn_egg", () -> new DeferredSpawnEggItem(
					PRIEST_KNIGHT, 0xF1ECDE, 0x7EDCFF, new Item.Properties()));

	public PriestKnightMod(IEventBus modEventBus) {
		ENTITIES.register(modEventBus);
		ITEMS.register(modEventBus);

		modEventBus.addListener((EntityAttributeCreationEvent event) ->
				event.put(PRIEST_KNIGHT.get(), PriestKnightEntity.createAttributes().build()));

		modEventBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
			if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
				event.accept(PRIEST_KNIGHT_SPAWN_EGG.get());
			}
		});

		LOGGER.info("Priest Knight loaded — quartz and calcite bless the battlefield");
	}
}
