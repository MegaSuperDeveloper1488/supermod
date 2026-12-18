package com.dakvas.priestknight.client;

import com.dakvas.priestknight.PriestKnightMod;
import com.dakvas.priestknight.PriestKnightVariant;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client-only registration of the four amethyst knight models and renderers. */
@EventBusSubscriber(modid = PriestKnightMod.MOD_ID, value = Dist.CLIENT)
public final class PriestKnightClient {
	private PriestKnightClient() {
	}

	@SubscribeEvent
	public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		for (PriestKnightVariant variant : PriestKnightVariant.values()) {
			event.registerLayerDefinition(VariantPriestKnightModel.layerLocation(variant),
					() -> VariantPriestKnightModel.createBodyLayer(variant));
		}
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		for (PriestKnightVariant variant : PriestKnightVariant.values()) {
			event.registerEntityRenderer(
					PriestKnightMod.ENTITY_TYPES.get(variant).get(),
					context -> new VariantPriestKnightRenderer(context, variant));
		}
		event.registerEntityRenderer(
				PriestKnightMod.AMETHYST_BOLT.get(),
				context -> new ThrownItemRenderer<>(context, 1.35F, true));
	}
}
