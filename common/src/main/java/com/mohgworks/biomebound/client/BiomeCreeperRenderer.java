package com.mohgworks.biomebound.client;

import com.mohgworks.biomebound.Biomebound;
import com.mohgworks.biomebound.entity.BiomeCreeper;
import com.mohgworks.biomebound.entity.Kind;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CreeperPowerLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Like the vanilla creeper renderer, with the variant's own model, texture and glow layer. */
public class BiomeCreeperRenderer extends MobRenderer<BiomeCreeper, CreeperRenderState, CreeperModel> {
    private static final Vec3 BURIED_OFFSET = new Vec3(0.0, -1.15, 0.0);
    private final Identifier texture;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public BiomeCreeperRenderer(EntityRendererProvider.Context context, Kind kind) {
        super(context, new CreeperModel(context.bakeLayer(ModClient.layer(kind))), 0.5F);
        this.texture = Biomebound.id("textures/entity/creeper/" + kind.id() + "_creeper.png");
        this.addLayer(new CreeperPowerLayer((RenderLayerParent) this, context.getModelSet()));
        if (ModClient.hasGlow(kind)) {
            this.addLayer(new GlowLayer(this, Biomebound.id("textures/entity/creeper/" + kind.id() + "_creeper_glow.png")));
        }
    }

    @Override
    protected void scale(CreeperRenderState state, PoseStack poseStack) {
        float g = state.swelling;
        float wobble = 1.0F + Mth.sin(g * 100.0F) * g * 0.01F;
        g = Math.clamp(g, 0.0F, 1.0F);
        g *= g;
        g *= g;
        float s = (1.0F + g * 0.4F) * wobble;
        float hs = (1.0F + g * 0.1F) / wobble;
        poseStack.scale(s, hs, s);
    }

    @Override
    protected float getWhiteOverlayProgress(CreeperRenderState state) {
        float step = state.swelling;
        return (int) (step * 10.0F) % 2 == 0 ? 0.0F : Math.clamp(step, 0.5F, 1.0F);
    }

    @Override
    public Vec3 getRenderOffset(CreeperRenderState state) {
        return state instanceof BiomeCreeperRenderState s && s.buried ? BURIED_OFFSET : super.getRenderOffset(state);
    }

    @Override
    protected float getShadowRadius(CreeperRenderState state) {
        return state instanceof BiomeCreeperRenderState s && s.buried ? 0.0F : super.getShadowRadius(state);
    }

    @Override
    public Identifier getTextureLocation(CreeperRenderState state) {
        return texture;
    }

    @Override
    public CreeperRenderState createRenderState() {
        return new BiomeCreeperRenderState();
    }

    @Override
    public void extractRenderState(BiomeCreeper entity, CreeperRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.swelling = entity.getSwelling(partialTicks);
        state.isPowered = entity.isPowered();
        if (state instanceof BiomeCreeperRenderState s) {
            s.kind = entity.kind();
            s.buried = entity.isBuried();
        }
    }
}
