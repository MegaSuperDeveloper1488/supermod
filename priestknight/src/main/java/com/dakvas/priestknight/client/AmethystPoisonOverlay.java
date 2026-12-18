package com.dakvas.priestknight.client;

import com.dakvas.priestknight.PriestKnightMod;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * Amethyst Poison screen effect for the local player: pulsing violet tint,
 * crystalline vignette with amethyst shards and drifting crystal sparkles.
 */
@EventBusSubscriber(modid = PriestKnightMod.MOD_ID, value = Dist.CLIENT)
public final class AmethystPoisonOverlay {
	private static final ResourceLocation OVERLAY = ResourceLocation.fromNamespaceAndPath(
			PriestKnightMod.MOD_ID, "textures/misc/amethyst_poison_overlay.png");

	private AmethystPoisonOverlay() {
	}

	@SubscribeEvent
	public static void onRenderGui(RenderGuiEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null) {
			return;
		}
		MobEffectInstance effect = player.getEffect(PriestKnightMod.AMETHYST_POISON);
		if (effect == null) {
			return;
		}

		GuiGraphics graphics = event.getGuiGraphics();
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		float time = (player.tickCount + (System.currentTimeMillis() % 50L) / 50.0F) * 0.22F;
		float pulse = 0.5F + 0.5F * Mth.sin(time);

		// Pulsing violet screen tint (semi-transparent ARGB fill).
		int tintAlpha = (int) (18.0F + 14.0F * pulse);
		graphics.fill(0, 0, width, height, (tintAlpha << 24) | 0x7A2FC0);

		// Stretched crystalline vignette texture. The plain GuiGraphics.blit
		// path does not enable blending itself, so enable standard alpha blending
		// explicitly or the RGBA overlay is drawn opaque.
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		graphics.pose().pushPose();
		graphics.pose().scale(width / 512.0F, height / 512.0F, 1.0F);
		graphics.blit(OVERLAY, 0, 0, 0.0F, 0.0F, 512, 512, 512, 512);
		graphics.pose().popPose();

		// A few drifting amethyst sparkles near the edges of the screen.
		for (int i = 0; i < 12; i++) {
			float speed = 0.35F + (i % 4) * 0.09F;
			float phase = time * speed + i * 1.7F;
			float fx = (Mth.sin(phase) * 0.5F + 0.5F) * width;
			float fy = (Mth.cos(phase * 1.31F + i) * 0.5F + 0.5F) * height;
			// keep sparkles mostly around the outer third of the screen
			if (fx > width * 0.22F && fx < width * 0.78F && fy > height * 0.22F && fy < height * 0.78F) {
				continue;
			}
			int size = 2 + (i % 3);
			int alpha = (int) (90.0F + 110.0F * (0.5F + 0.5F * Mth.sin(time * 2.0F + i * 2.1F)));
			int color = (alpha << 24) | ((i % 2 == 0) ? 0xD9B8FF : 0xF4E8FF);
			int x = Mth.floor(fx);
			int y = Mth.floor(fy);
			graphics.fill(x, y, x + size, y + size, color);
			graphics.fill(x + 1, y - 1, x + size - 1, y + size + 1, (alpha << 24) | 0xFFFFFF);
		}
	}
}
