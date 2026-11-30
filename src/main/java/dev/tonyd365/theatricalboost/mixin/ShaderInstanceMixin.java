package dev.tonyd365.theatricalboost.mixin;

import dev.tonyd365.theatricalboost.HalfBeams;
import net.minecraft.client.renderer.ShaderInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft sets ScreenSize to the window's size on every draw; a beam in the small picture needs the picture's. */
@Mixin(ShaderInstance.class)
abstract class ShaderInstanceMixin {
    @Inject(method = "apply", at = @At("HEAD"))
    private void theatricalboost$size(CallbackInfo ci) {
        HalfBeams.beforeApply((ShaderInstance) (Object) this);
    }
}
