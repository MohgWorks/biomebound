package com.mohgworks.biomebound.fabric;

import com.mohgworks.biomebound.Biomebound;
import com.mohgworks.biomebound.Common;
import com.mohgworks.biomebound.entity.ModEntities;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class BiomeboundFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Biomebound.register();
        ModEntities.CREEPERS.forEach((kind, type) -> FabricDefaultAttributeRegistry.register(type, ModEntities.attributes(kind)));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Common.TAB_KEY, FabricItemGroup.builder()
                .title(Common.TAB_TITLE)
                .icon(Common::tabIcon)
                .displayItems((parameters, output) -> Common.fillTab(output::accept))
                .build());
    }
}
