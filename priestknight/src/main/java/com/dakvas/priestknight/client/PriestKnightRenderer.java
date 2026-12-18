package com.dakvas.priestknight.client;

import com.dakvas.priestknight.PriestKnightMod;
import com.dakvas.priestknight.entity.PriestKnightEntity;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

/** Renderer with a cutout base texture plus an additive glow layer (eyes, halo, crystals). */
public class PriestKnightRenderer extends MobRenderer<PriestKnightEntity, PriestKnightModel> {
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
			PriestKnightMod.MOD_ID, "textures/entity/priest_knight.png");
	private static final ResourceLocation GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
			PriestKnightMod.MOD_ID, "textures/entity/priest_knight_glow.png");

	public PriestKnightRenderer(EntityRendererProvider.Context context) {
		super(context, new PriestKnightModel(context.bakeLayer(PriestKnightModel.LAYER_LOCATION)), 0.45F);
		this.addLayer(new PriestKnightGlowLayer(this));
		this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
	}

	@Override
	public ResourceLocation getTextureLocation(PriestKnightEntity entity) {
		return TEXTURE;
	}

	private static final class PriestKnightGlowLayer
			extends EyesLayer<PriestKnightEntity, PriestKnightModel> {
		private PriestKnightGlowLayer(RenderLayerParent<PriestKnightEntity, PriestKnightModel> parent) {
			super(parent);
		}

		@Override
		public RenderType renderType() {
			return RenderType.eyes(GLOW_TEXTURE);
		}
	}
}
