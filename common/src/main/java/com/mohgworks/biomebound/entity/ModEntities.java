package com.mohgworks.biomebound.entity;

import com.mohgworks.biomebound.Biomebound;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;

public final class ModEntities {
    public static final Map<Kind, EntityType<BiomeCreeper>> CREEPERS = new EnumMap<>(Kind.class);

    private ModEntities() {}

    public static void register() {
        for (Kind kind : Kind.values()) {
            ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Biomebound.id(kind.entityName()));
            EntityType.Builder<BiomeCreeper> builder = EntityType.Builder
                    .<BiomeCreeper>of((type, level) -> new BiomeCreeper(type, level, kind), MobCategory.MONSTER)
                    .sized(0.6F, 1.7F)
                    .clientTrackingRange(8)
                    .notInPeaceful();
            if (kind.fireImmune) builder.fireImmune();
            CREEPERS.put(kind, Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key)));
        }
    }

    public static Kind kindOf(EntityType<?> type) {
        for (Map.Entry<Kind, EntityType<BiomeCreeper>> e : CREEPERS.entrySet()) {
            if (e.getValue() == type) return e.getKey();
        }
        return null;
    }

    public static AttributeSupplier.Builder attributes(Kind kind) {
        return Creeper.createAttributes().add(Attributes.MOVEMENT_SPEED, kind.speed);
    }
}
