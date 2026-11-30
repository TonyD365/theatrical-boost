package dev.tonyd365.theatricalboost;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TheatricalBoost implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("Theatrical Boost");
    public static final Config CONFIG = Config.load();

    @Override
    public void onInitializeClient() {
        if (!FabricLoader.getInstance().isModLoaded("theatricalextralights")) {
            LOGGER.info("Theatrical: Extra Lights isn't installed; nothing to do");
            return;
        }
        CoreShaderRegistrationCallback.EVENT.register(c -> {
            HalfBeams.upscale = null;
            c.register(new ResourceLocation("theatricalboost", "beam_upscale"), DefaultVertexFormat.POSITION, s -> HalfBeams.upscale = s);
        });
        ClientCommandRegistrationCallback.EVENT.register((d, access) -> {
            var quality = literal("quality");
            for (Config.Quality q : Config.Quality.values()) {
                quality.then(literal(q.name().toLowerCase(java.util.Locale.ROOT)).executes(c -> {
                    CONFIG.quality = q;
                    CONFIG.save();
                    c.getSource().sendFeedback(Component.translatable("theatricalboost.quality", q.name().toLowerCase(java.util.Locale.ROOT)));
                    return 1;
                }));
            }
            d.register(literal("theatricalboost").then(quality)
                    .then(literal("target").then(argument("fps", IntegerArgumentType.integer(10, 240)).executes(c -> {
                        CONFIG.targetFps = IntegerArgumentType.getInteger(c, "fps");
                        CONFIG.save();
                        c.getSource().sendFeedback(Component.translatable("theatricalboost.target", CONFIG.targetFps));
                        return 1;
                    })))
                    .then(literal("stats").executes(c -> {
                        c.getSource().sendFeedback(Component.translatable("theatricalboost.stats", HalfBeams.lastBeams,
                                HalfBeams.lastWidth == 0 ? "full" : HalfBeams.lastWidth + "x" + HalfBeams.lastHeight,
                                HalfBeams.AUTO.level, Boolean.toString(BeamShader.patched), Minecraft.getInstance().getFps()));
                        return 1;
                    })));
        });
        SelfTest.register();
        LOGGER.info("Theatrical Boost loaded");
    }
}
