package com.mohgworks.biomebound.client;

import com.mohgworks.biomebound.Biomebound;
import com.mohgworks.biomebound.entity.BiomeCreeper;
import com.mohgworks.biomebound.entity.Kind;
import com.mohgworks.biomebound.entity.ModEntities;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client registrations: model layers and renderers for the twelve creepers. */
public final class ModClient {
    public interface Registrar<T> {
        void register(EntityType<? extends BiomeCreeper> type, T value);
    }

    /** Variants that ship a _glow texture. Keep in sync with assets/biomebound/textures/entity/creeper. */
    private static final Set<Kind> GLOW = EnumSet.of(Kind.SULFUR, Kind.GLACIAL, Kind.MIRE, Kind.BLOOM, Kind.PALE, Kind.VINE, Kind.EMBER);

    private ModClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) ->
                registerLayers(event::registerLayerDefinition));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                registerEntityRenderers(event::registerEntityRenderer));
    }

    public static ModelLayerLocation layer(Kind kind) {
        return new ModelLayerLocation(Biomebound.id(kind.entityName()), "main");
    }

    public static boolean hasGlow(Kind kind) {
        return GLOW.contains(kind);
    }

    public static void registerLayers(BiConsumer<ModelLayerLocation, Supplier<LayerDefinition>> registrar) {
        for (Kind kind : Kind.values()) {
            registrar.accept(layer(kind), () -> BiomeCreeperModels.create(kind));
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerEntityRenderers(Registrar<EntityRendererProvider<BiomeCreeper>> registrar) {
        ModEntities.CREEPERS.forEach((kind, type) -> {
            EntityRendererProvider provider = context -> new BiomeCreeperRenderer(context, kind);
            registrar.register(type, (EntityRendererProvider<BiomeCreeper>) provider);
        });
    }
}
