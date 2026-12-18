package com.dakvas.priestknight.client;

import com.dakvas.priestknight.PriestKnightMod;
import com.dakvas.priestknight.PriestKnightVariant;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client-only registration of the Priest Knight models and renderers. */
@EventBusSubscriber(modid = PriestKnightMod.MOD_ID, value = Dist.CLIENT)
public final class PriestKnightClient {
	private PriestKnightClient() {
	}

	@SubscribeEvent
	public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(PriestKnightModel.LAYER_LOCATION, PriestKnightModel::createBodyLayer);
		for (PriestKnightVariant variant : PriestKnightVariant.values()) {
			if (variant.original) {
				continue;
			}
			event.registerLayerDefinition(VariantPriestKnightModel.layerLocation(variant),
					() -> VariantPriestKnightModel.createBodyLayer(variant));
		}
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(
				PriestKnightMod.ENTITY_TYPES.get(PriestKnightVariant.PRIEST_KNIGHT).get(),
				PriestKnightRenderer::new);
		for (PriestKnightVariant variant : PriestKnightVariant.values()) {
			if (variant.original) {
				continue;
			}
			event.registerEntityRenderer(
					PriestKnightMod.ENTITY_TYPES.get(variant).get(),
					context -> new VariantPriestKnightRenderer(context, variant));
		}
	}
}
