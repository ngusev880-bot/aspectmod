package com.nikita.aspectmod.mixin;

import com.nikita.aspectmod.AspectModClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class SuperOptimizationMixin {

    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true, require = 0)
    private void killClouds(CallbackInfo ci) {
        if (AspectModClient.disableParticles) ci.cancel();
    }

    @Inject(method = "renderWeather", at = @At("HEAD"), cancellable = true, require = 0)
    private void killWeather(CallbackInfo ci) {
        if (AspectModClient.disableParticles) ci.cancel();
    }

    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true, require = 0)
    private void killSky(CallbackInfo ci) {
        if (AspectModClient.disableParticles) ci.cancel();
    }
}
