package dev.tonyd365.theatricalboost.mixin;

import com.github.dumann089.theatricalextralights.client.render.beam.raymarch.RaymarchBeamRenderer;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tonyd365.theatricalboost.HalfBeams;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the ray-marched beams into a smaller picture, put over the scene once all are drawn. */
@Mixin(RaymarchBeamRenderer.class)
abstract class RaymarchMixin {
    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V"))
    private void theatricalboost$draw(BufferBuilder.RenderedBuffer buffer) {
        HalfBeams.draw(buffer);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void theatricalboost$finish(MultiBufferSource.BufferSource buffers, PoseStack pose, Camera camera, float partial, CallbackInfo ci) {
        HalfBeams.finish();
    }
}
