package com.mohgworks.biomebound.neoforge;

import com.mohgworks.biomebound.Biomebound;
import com.mohgworks.biomebound.Common;
import com.mohgworks.biomebound.entity.ModEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Biomebound.MOD_ID)
public class BiomeboundNeoForge {
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Biomebound.MOD_ID);

    public BiomeboundNeoForge(IEventBus modBus) {
        // The shared code registers straight into the vanilla registries, which are open while RegisterEvent runs.
        modBus.addListener(EventPriority.HIGHEST, (RegisterEvent event) -> Biomebound.register());
        modBus.addListener((EntityAttributeCreationEvent event) ->
                ModEntities.CREEPERS.forEach((kind, type) -> event.put(type, ModEntities.attributes(kind).build())));
        TABS.register(Common.TAB_KEY.identifier().getPath(), () -> CreativeModeTab.builder()
                .title(Common.TAB_TITLE)
                .icon(Common::tabIcon)
                .displayItems((parameters, output) -> Common.fillTab(output::accept))
                .build());
        TABS.register(modBus);
    }
}
