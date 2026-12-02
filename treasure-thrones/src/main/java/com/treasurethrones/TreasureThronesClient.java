package com.treasurethrones;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.NoopRenderer;

public class TreasureThronesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // The seat is invisible; it only exists so players can sit on thrones.
        EntityRendererRegistry.register(TreasureThronesMod.SEAT, NoopRenderer::new);
    }
}
