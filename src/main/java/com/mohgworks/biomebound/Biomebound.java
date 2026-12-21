package com.mohgworks.biomebound;

import com.mohgworks.biomebound.client.ModClient;
import com.mohgworks.biomebound.entity.Kind;
import com.mohgworks.biomebound.entity.ModEntities;
import com.mohgworks.biomebound.entity.Spawning;
import com.mohgworks.biomebound.item.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;

@Mod(Biomebound.MOD_ID)
public final class Biomebound {
    public static final String MOD_ID = "biomebound";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Biomebound() {
        BiomeboundConfig.load();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(EventPriority.HIGHEST, Biomebound::register);
        modBus.addListener((EntityAttributeCreationEvent event) ->
                ModEntities.CREEPERS.forEach((kind, type) -> event.put(type, ModEntities.attributes(kind).build())));
        MinecraftForge.EVENT_BUS.addListener(Spawning::onFinalizeSpawn);
        if (FMLEnvironment.dist == Dist.CLIENT) ModClient.init(modBus);
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.ENTITY_TYPE, helper -> ModEntities.register(helper));
        event.register(Registries.ITEM, helper -> ModItems.register(helper));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(id("biomebound"), CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.biomebound"))
                .icon(() -> new ItemStack(ModItems.SPAWN_EGGS.get(Kind.GLACIAL)))
                .displayItems((parameters, output) -> ModItems.SPAWN_EGGS.values().forEach(output::accept))
                .build()));
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
