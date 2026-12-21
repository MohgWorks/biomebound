package com.mohgworks.biomebound.client;

import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;

/** Full-bright pixels: magma cracks, crystals, glowing eyes. */
public class GlowLayer extends EyesLayer<Creeper, CreeperModel<Creeper>> {
    private final RenderType type;

    public GlowLayer(RenderLayerParent<Creeper, CreeperModel<Creeper>> renderer, ResourceLocation texture) {
        super(renderer);
        this.type = RenderType.eyes(texture);
    }

    @Override
    public RenderType renderType() {
        return type;
    }
}
