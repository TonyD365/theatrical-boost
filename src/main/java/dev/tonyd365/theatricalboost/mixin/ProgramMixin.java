package dev.tonyd365.theatricalboost.mixin;

import com.mojang.blaze3d.shaders.Program;
import dev.tonyd365.theatricalboost.BeamShader;
import java.io.InputStream;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Hands the beam shader's source through {@link BeamShader} as it is loaded. */
@Mixin(Program.class)
abstract class ProgramMixin {
    @ModifyVariable(method = "compileShader", at = @At("HEAD"), argsOnly = true)
    private static InputStream theatricalboost$source(InputStream in, Program.Type type, String name) {
        return type == Program.Type.FRAGMENT && name.contains("beam_raymarch") ? BeamShader.patch(in) : in;
    }
}
