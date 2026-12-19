package com.mohgworks.biomebound.mixin;

import com.mohgworks.biomebound.entity.BiomeCreeper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Biome creepers run their own blast. */
@Mixin(Creeper.class)
public abstract class CreeperMixin {
    @Inject(method = "explodeCreeper", at = @At("HEAD"), cancellable = true)
    private void biomebound$explode(CallbackInfo ci) {
        if ((Object) this instanceof BiomeCreeper creeper) {
            if (creeper.level() instanceof ServerLevel level) creeper.explode(level);
            ci.cancel();
        }
    }
}
