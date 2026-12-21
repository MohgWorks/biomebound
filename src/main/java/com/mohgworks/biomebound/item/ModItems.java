package com.mohgworks.biomebound.item;

import com.mohgworks.biomebound.Biomebound;
import com.mohgworks.biomebound.entity.Kind;
import com.mohgworks.biomebound.entity.ModEntities;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.RegisterEvent;

public final class ModItems {
    public static final Map<Kind, Item> SPAWN_EGGS = new EnumMap<>(Kind.class);

    private ModItems() {}

    public static void register(RegisterEvent.RegisterHelper<Item> helper) {
        for (Kind kind : Kind.values()) {
            // Items register before entity types on Forge, so the egg looks its entity up lazily.
            // White tints leave the egg's own texture untouched.
            Item egg = new ForgeSpawnEggItem(() -> ModEntities.CREEPERS.get(kind), 0xFFFFFF, 0xFFFFFF, new Item.Properties());
            SPAWN_EGGS.put(kind, egg);
            helper.register(Biomebound.id(kind.entityName() + "_spawn_egg"), egg);
        }
    }
}
