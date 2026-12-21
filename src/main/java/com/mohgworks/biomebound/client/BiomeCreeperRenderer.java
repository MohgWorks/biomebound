package com.mohgworks.biomebound.client;

import com.mohgworks.biomebound.Biomebound;
import com.mohgworks.biomebound.entity.BiomeCreeper;
import com.mohgworks.biomebound.entity.Kind;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CreeperPowerLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;

/** Like the vanilla creeper renderer, with the variant's own model, texture and glow layer. */
public class BiomeCreeperRenderer extends MobRenderer<Creeper, CreeperModel<Creeper>> {
    private static final Vec3 BURIED_OFFSET = new Vec3(0.0, -1.15, 0.0);
    private final ResourceLocation texture;

    public BiomeCreeperRenderer(EntityRendererProvider.Context context, Kind kind) {
        super(context, new CreeperModel<>(context.bakeLayer(ModClient.layer(kind))), 0.5F);
        this.texture = Biomebound.id("textures/entity/creeper/" + kind.id() + "_creeper.png");
        this.addLayer(new CreeperPowerLayer(this, context.getModelSet()));
        if (ModClient.hasGlow(kind)) {
            this.addLayer(new GlowLayer(this, Biomebound.id("textures/entity/creeper/" + kind.id() + "_creeper_glow.png")));
        }
    }

    private static boolean buried(Creeper creeper) {
        return creeper instanceof BiomeCreeper b && b.isBuried();
    }

    @Override
    protected void scale(Creeper creeper, PoseStack poseStack, float partialTick) {
        float g = creeper.getSwelling(partialTick);
        float wobble = 1.0F + Mth.sin(g * 100.0F) * g * 0.01F;
        g = Mth.clamp(g, 0.0F, 1.0F);
        g *= g;
        g *= g;
        float s = (1.0F + g * 0.4F) * wobble;
        float hs = (1.0F + g * 0.1F) / wobble;
        poseStack.scale(s, hs, s);
    }

    @Override
    protected float getWhiteOverlayProgress(Creeper creeper, float partialTick) {
        float step = creeper.getSwelling(partialTick);
        return (int) (step * 10.0F) % 2 == 0 ? 0.0F : Mth.clamp(step, 0.5F, 1.0F);
    }

    @Override
    public Vec3 getRenderOffset(Creeper creeper, float partialTick) {
        return buried(creeper) ? BURIED_OFFSET : super.getRenderOffset(creeper, partialTick);
    }

    @Override
    public void render(Creeper creeper, float yaw, float partialTick, PoseStack poseStack,
                       net.minecraft.client.renderer.MultiBufferSource buffers, int light) {
        // No shadow while buried; the dispatcher reads shadowRadius after this call.
        this.shadowRadius = buried(creeper) ? 0.0F : 0.5F;
        super.render(creeper, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Creeper creeper) {
        return texture;
    }
}
