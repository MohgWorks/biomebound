package com.mohgworks.biomebound.neoforge;

import com.mohgworks.biomebound.Biomebound;
import com.mohgworks.biomebound.client.ModClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = Biomebound.MOD_ID, dist = Dist.CLIENT)
public class BiomeboundNeoForgeClient {
    public BiomeboundNeoForgeClient(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) ->
                ModClient.registerLayers(event::registerLayerDefinition));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                ModClient.registerEntityRenderers(event::registerEntityRenderer));
    }
}
