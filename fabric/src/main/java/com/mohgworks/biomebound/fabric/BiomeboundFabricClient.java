package com.mohgworks.biomebound.fabric;

import com.mohgworks.biomebound.client.ModClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;

public class BiomeboundFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModClient.registerLayers((location, definition) -> ModelLayerRegistry.registerModelLayer(location, definition::get));
        ModClient.registerEntityRenderers((id, provider) -> Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, id, provider));
    }
}
