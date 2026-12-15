package com.example.grinner.client;

import com.example.grinner.GrinnerMod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class ClientSetup {
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GrinnerMod.GRINNER.get(), GrinnerRenderer::new);
    }
}
