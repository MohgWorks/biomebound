package com.mohgworks.biomebound.item;

import com.mohgworks.biomebound.Biomebound;
import com.mohgworks.biomebound.entity.Kind;
import com.mohgworks.biomebound.entity.ModEntities;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
    public static final Map<Kind, Item> SPAWN_EGGS = new EnumMap<>(Kind.class);

    private ModItems() {}

    public static void register() {
        for (Kind kind : Kind.values()) {
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Biomebound.id(kind.entityName() + "_spawn_egg"));
            Item.Properties props = new Item.Properties().spawns(ModEntities.CREEPERS.get(kind))
                    .dispensed(DispenseBehaviorIds.SPAWN_EGG).setId(key);
            SPAWN_EGGS.put(kind, Registry.register(BuiltInRegistries.ITEM, key, new SpawnEggItem(props)));
        }
    }
}
