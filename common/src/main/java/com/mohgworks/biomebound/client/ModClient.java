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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Client registrations shared by both loaders. */
public final class ModClient {
    public interface Registrar<T> {
        void register(Identifier id, T value);
    }

    /** Variants that ship a _glow texture. Keep in sync with assets/biomebound/textures/entity/creeper. */
    private static final Set<Kind> GLOW = EnumSet.of(Kind.SULFUR, Kind.GLACIAL, Kind.MIRE, Kind.BLOOM, Kind.PALE, Kind.VINE, Kind.EMBER);

    private ModClient() {}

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

    public static void registerEntityRenderers(Registrar<EntityRendererProvider<?>> registrar) {
        ModEntities.CREEPERS.forEach((kind, type) -> {
            EntityRendererProvider<BiomeCreeper> provider = context -> new BiomeCreeperRenderer(context, kind);
            registrar.register(BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
        });
    }
}
