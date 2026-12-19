package com.mohgworks.biomebound.neoforge;

import com.mohgworks.biomebound.Biomebound;
import com.mohgworks.biomebound.client.ModClient;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = Biomebound.MOD_ID, dist = Dist.CLIENT)
public class BiomeboundNeoForgeClient {
    public BiomeboundNeoForgeClient(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) ->
                ModClient.registerLayers(event::registerLayerDefinition));
        modBus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(ClientRegistries.ENTITY_RENDERER)) {
                ModClient.registerEntityRenderers((id, provider) -> event.register(ClientRegistries.ENTITY_RENDERER, id, () -> provider));
            }
        });
    }
}
