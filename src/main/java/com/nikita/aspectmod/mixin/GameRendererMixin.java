package com.nikita.aspectmod.mixin;

import com.nikita.aspectmod.AspectModClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.joml.Matrix4f;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void forceSquareAspect(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (AspectModClient.isSquare) {
            Matrix4f original = cir.getReturnValue();
            // Меняем соотношение сторон на 1:1
            original.m00(original.m11()); 
            cir.setReturnValue(original);
        }
    }
}
