package com.mohgworks.biomebound.fabric;

import com.mohgworks.biomebound.client.ModClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class BiomeboundFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModClient.registerLayers((location, definition) -> EntityModelLayerRegistry.registerModelLayer(location, definition::get));
        ModClient.registerEntityRenderers(EntityRendererRegistry::register);
    }
}
