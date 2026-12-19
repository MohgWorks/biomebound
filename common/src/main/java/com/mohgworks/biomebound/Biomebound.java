package com.mohgworks.biomebound;

import com.mohgworks.biomebound.entity.ModEntities;
import com.mohgworks.biomebound.item.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class Biomebound {
    public static final String MOD_ID = "biomebound";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static boolean registered;

    private Biomebound() {}

    /**
     * Registers everything into the vanilla registries. Fabric calls this from its initializer;
     * NeoForge calls it from the first RegisterEvent, while the registries are open.
     */
    public static void register() {
        if (registered) return;
        registered = true;
        BiomeboundConfig.load();
        ModEntities.register();
        ModItems.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
