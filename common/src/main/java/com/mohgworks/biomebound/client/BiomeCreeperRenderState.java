package com.mohgworks.biomebound.client;

import com.mohgworks.biomebound.entity.Kind;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;

public class BiomeCreeperRenderState extends CreeperRenderState {
    public Kind kind = Kind.DAPPLED;
    public boolean buried;
}
