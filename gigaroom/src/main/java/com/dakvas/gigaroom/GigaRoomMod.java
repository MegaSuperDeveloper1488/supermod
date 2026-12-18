package com.dakvas.gigaroom;

import com.dakvas.gigaroom.block.PurpleLightBlock;
import com.dakvas.gigaroom.room.RoomReplicator;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Giga Room — entry point (NeoForge 1.21.1).
 *
 * <p>Отдельный мод: бесконечная комната-ловушка. Коснувшись блока
 * {@code gigaroom:purple_light}, игрок попадает в пустое измерение
 * {@code gigaroom:void} внутри комнаты 7×7×7; при прокапывании в соседнюю
 * комнату вокруг неё достраиваются новые комнаты.</p>
 */
@Mod(GigaRoomMod.MOD_ID)
public class GigaRoomMod {
	public static final String MOD_ID = "gigaroom";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

	/** gigaroom:purple_light — невидимый неосязаемый источник света и триггер ловушки. */
	public static final DeferredBlock<PurpleLightBlock> PURPLE_LIGHT = BLOCKS.register("purple_light",
			() -> new PurpleLightBlock(BlockBehaviour.Properties.of()
					.replaceable()
					.strength(-1.0F, 3600000.8F)
					.lightLevel(state -> 15)
					.noLootTable()
					.noCollission()
					.noOcclusion()
					.pushReaction(PushReaction.DESTROY)
					.isViewBlocking((state, level, pos) -> false)
					.isSuffocating((state, level, pos) -> false)
					.isValidSpawn((state, level, pos, entityType) -> false)
					.noTerrainParticles()));

	public static final DeferredItem<BlockItem> PURPLE_LIGHT_ITEM = ITEMS.registerSimpleBlockItem(
			"purple_light", PURPLE_LIGHT);

	public GigaRoomMod(IEventBus modEventBus) {
		BLOCKS.register(modEventBus);
		ITEMS.register(modEventBus);

		modEventBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
			if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
				event.accept(PURPLE_LIGHT_ITEM.get());
			}
		});

		RoomReplicator.register();

		LOGGER.info("Giga Room loaded — vibe coding is everything!");
	}
}
