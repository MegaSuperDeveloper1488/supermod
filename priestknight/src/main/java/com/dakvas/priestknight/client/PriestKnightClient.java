package com.dakvas.priestknight.client;

import com.dakvas.priestknight.PriestKnightMod;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client-only registration of the Priest Knight model and renderer. */
@EventBusSubscriber(modid = PriestKnightMod.MOD_ID, value = Dist.CLIENT)
public final class PriestKnightClient {
	private PriestKnightClient() {
	}

	@SubscribeEvent
	public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(PriestKnightModel.LAYER_LOCATION, PriestKnightModel::createBodyLayer);
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(PriestKnightMod.PRIEST_KNIGHT.get(), PriestKnightRenderer::new);
	}
}
