package com.dakvas.priestknight.client;

import com.dakvas.priestknight.PriestKnightMod;
import com.dakvas.priestknight.PriestKnightVariant;
import com.dakvas.priestknight.entity.PriestKnightEntity;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

/** Renderer for the five new visual variants (each with its own texture and glow map). */
public class VariantPriestKnightRenderer extends MobRenderer<PriestKnightEntity, VariantPriestKnightModel> {
	private final ResourceLocation texture;

	public VariantPriestKnightRenderer(EntityRendererProvider.Context context, PriestKnightVariant variant) {
		super(context, new VariantPriestKnightModel(
				context.bakeLayer(VariantPriestKnightModel.layerLocation(variant)), variant), 0.45F);
		this.texture = ResourceLocation.fromNamespaceAndPath(PriestKnightMod.MOD_ID, variant.texturePath());
		ResourceLocation glow = ResourceLocation.fromNamespaceAndPath(PriestKnightMod.MOD_ID, variant.glowTexturePath());
		this.addLayer(new VariantGlowLayer(this, glow));
		this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
	}

	@Override
	public ResourceLocation getTextureLocation(PriestKnightEntity entity) {
		return this.texture;
	}

	private static final class VariantGlowLayer
			extends EyesLayer<PriestKnightEntity, VariantPriestKnightModel> {
		private final RenderType renderType;

		private VariantGlowLayer(RenderLayerParent<PriestKnightEntity, VariantPriestKnightModel> parent,
				ResourceLocation glowTexture) {
			super(parent);
			this.renderType = RenderType.eyes(glowTexture);
		}

		@Override
		public RenderType renderType() {
			return this.renderType;
		}
	}
}
