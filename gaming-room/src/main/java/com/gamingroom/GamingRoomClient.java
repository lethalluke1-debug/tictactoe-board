package com.gamingroom;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.NoopRenderer;

public class GamingRoomClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // The seat is invisible; it only exists so players can sit.
        EntityRendererRegistry.register(GamingRoomMod.SEAT, NoopRenderer::new);
    }
}
