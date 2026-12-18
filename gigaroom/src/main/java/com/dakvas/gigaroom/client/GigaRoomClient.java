package com.dakvas.gigaroom.client;

import com.dakvas.gigaroom.GigaRoomMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * Client-side screen fade: whenever the player changes dimension (entering the
 * room void or leaving it by death/respawn), a black overlay fades out.
 */
@EventBusSubscriber(modid = GigaRoomMod.MOD_ID, value = Dist.CLIENT)
public class GigaRoomClient {
	private static final int FADE_TICKS = 30;

	private static int fade = 0;
	private static ResourceKey<Level> lastDimension = null;

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft client = Minecraft.getInstance();
		ClientLevel level = client.level;
		ResourceKey<Level> dim = level == null ? null : level.dimension();
		if (dim != null && !dim.equals(lastDimension)) {
			if (lastDimension != null) {
				// Dimension changed: start fully black and fade in.
				fade = FADE_TICKS;
			}
			lastDimension = dim;
		}
		if (fade > 0) {
			fade--;
		}
	}

	@SubscribeEvent
	public static void onRenderGui(RenderGuiEvent.Post event) {
		if (fade <= 0) {
			return;
		}
		GuiGraphics graphics = event.getGuiGraphics();
		int alpha = Math.min(255, Math.max(0, (int) (255.0F * fade / FADE_TICKS)));
		graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), alpha << 24);
	}
}
