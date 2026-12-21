package com.mohgworks.biomebound.entity;

import com.mohgworks.biomebound.Biomebound;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraftforge.registries.RegisterEvent;

public final class ModEntities {
    public static final Map<Kind, EntityType<BiomeCreeper>> CREEPERS = new EnumMap<>(Kind.class);

    private ModEntities() {}

    public static void register(RegisterEvent.RegisterHelper<EntityType<?>> helper) {
        for (Kind kind : Kind.values()) {
            EntityType.Builder<BiomeCreeper> builder = EntityType.Builder
                    .<BiomeCreeper>of((type, level) -> new BiomeCreeper(type, level, kind), MobCategory.MONSTER)
                    .sized(0.6F, 1.7F)
                    .clientTrackingRange(8);
            if (kind.fireImmune) builder.fireImmune();
            EntityType<BiomeCreeper> type = builder.build(Biomebound.id(kind.entityName()).toString());
            CREEPERS.put(kind, type);
            helper.register(Biomebound.id(kind.entityName()), type);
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
