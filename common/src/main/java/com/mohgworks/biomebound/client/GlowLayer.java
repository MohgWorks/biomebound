package com.mohgworks.biomebound.client;

import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Full-bright pixels: magma cracks, crystals, glowing eyes. */
public class GlowLayer extends EyesLayer<CreeperRenderState, CreeperModel> {
    private final RenderType type;

    public GlowLayer(RenderLayerParent<CreeperRenderState, CreeperModel> renderer, Identifier texture) {
        super(renderer);
        this.type = RenderTypes.eyes(texture);
    }

    @Override
    public RenderType renderType() {
        return type;
    }
}
