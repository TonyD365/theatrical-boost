package dev.tonyd365.theatricalboost;

import com.github.dumann089.theatricalextralights.client.render.beam.raymarch.SceneDepthCopy;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.AbstractUniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30C;

/** The small picture the beams are drawn into (half-float, so overlapping beams add up), and putting it over the scene. */
public final class HalfBeams {
    static ShaderInstance upscale;
    public static final AutoQuality AUTO = new AutoQuality();
    /** For the stats command and the self-test: beams drawn and picture size in the last frame. */
    public static int lastBeams, lastWidth, lastHeight;

    /** Self-test: waits for the GPU round the beams and adds up the time. */
    static boolean timing;
    static long ns;
    static int timed;
    private static long t0;

    private static int fbo, tex, width, height;
    private static int beams;
    private static boolean broken;

    private HalfBeams() {
    }

    private static float[] level() {
        return switch (TheatricalBoost.CONFIG.quality) {
            case FULL, OFF -> AutoQuality.LEVELS[0];
            case HALF -> AutoQuality.LEVELS[1];
            case QUARTER -> AutoQuality.LEVELS[4];
            case AUTO -> AutoQuality.LEVELS[AUTO.level];
        };
    }

    /** Draws one beam, in place of Extra Lights drawing it on the screen. */
    public static void draw(BufferBuilder.RenderedBuffer buffer) {
        ShaderInstance shader = RenderSystem.getShader();
        if (timing && beams == 0) {
            GL30C.glFinish();
            t0 = System.nanoTime();
        }
        float[] level = level();
        if (level[0] >= 1 || broken || upscale == null || shader == null) {
            beams += 1 << 16;
            BufferUploader.drawWithShader(buffer);
            return;
        }
        if ((beams & 0xFFFF) == 0 && !begin(level[0])) {
            BufferUploader.drawWithShader(buffer);
            return;
        }
        beams++;
        if (level[1] < 1 && shader.getUniform("StepCount") != null) {
            int steps = shader.getUniform("StepCount").getIntBuffer().get(0);
            shader.getUniform("StepCount").set(Math.max(4, Math.round(steps * level[1])));
        }
        drawing = shader;
        try {
            BufferUploader.drawWithShader(buffer);
        } finally {
            drawing = null;
        }
    }

    /** The shader drawing into the small picture right now. */
    private static ShaderInstance drawing;

    public static void beforeApply(ShaderInstance shader) {
        if (shader == drawing && shader != null) {
            set(shader, "ScreenSize").set((float) width, (float) height);
        }
    }

    private static AbstractUniform set(ShaderInstance s, String name) {
        return s.safeGetUniform(name);
    }

    private static boolean begin(float scale) {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        int w = Math.max(1, Math.round(main.width * scale)), h = Math.max(1, Math.round(main.height * scale));
        if (fbo == 0) {
            fbo = GlStateManager.glGenFramebuffers();
            tex = GlStateManager._genTexture();
        }
        GlStateManager._glBindFramebuffer(GL30C.GL_FRAMEBUFFER, fbo);
        if (w != width || h != height) {
            width = w;
            height = h;
            int unit = GL30C.glGetInteger(GL30C.GL_TEXTURE_BINDING_2D);
            GlStateManager._bindTexture(tex);
            GL30C.glTexImage2D(GL30C.GL_TEXTURE_2D, 0, GL30C.GL_RGBA16F, w, h, 0, GL30C.GL_RGBA, GL30C.GL_HALF_FLOAT, 0L);
            GlStateManager._texParameter(GL30C.GL_TEXTURE_2D, GL30C.GL_TEXTURE_MIN_FILTER, GL30C.GL_NEAREST);
            GlStateManager._texParameter(GL30C.GL_TEXTURE_2D, GL30C.GL_TEXTURE_MAG_FILTER, GL30C.GL_NEAREST);
            GlStateManager._texParameter(GL30C.GL_TEXTURE_2D, GL30C.GL_TEXTURE_WRAP_S, GL30C.GL_CLAMP_TO_EDGE);
            GlStateManager._texParameter(GL30C.GL_TEXTURE_2D, GL30C.GL_TEXTURE_WRAP_T, GL30C.GL_CLAMP_TO_EDGE);
            GlStateManager._bindTexture(unit);
            GlStateManager._glFramebufferTexture2D(GL30C.GL_FRAMEBUFFER, GL30C.GL_COLOR_ATTACHMENT0, GL30C.GL_TEXTURE_2D, tex, 0);
            if (GlStateManager.glCheckFramebufferStatus(GL30C.GL_FRAMEBUFFER) != GL30C.GL_FRAMEBUFFER_COMPLETE) {
                TheatricalBoost.LOGGER.warn("This GPU can't draw into a half-float picture; beams stay full size");
                broken = true;
                main.bindWrite(true);
                return false;
            }
        }
        GlStateManager._viewport(0, 0, w, h);
        RenderSystem.colorMask(true, true, true, true);
        GL30C.glClearBufferfv(GL30C.GL_COLOR, 0, new float[] {0, 0, 0, 0});
        return true;
    }

    /** All beams of the frame are drawn. */
    public static void finish() {
        int small = beams & 0xFFFF, all = small + (beams >> 16);
        beams = 0;
        if (all > 0) {
            lastBeams = all;
            lastWidth = small > 0 ? width : 0;
            lastHeight = small > 0 ? height : 0;
            if (TheatricalBoost.CONFIG.quality == Config.Quality.AUTO) {
                AUTO.frame(System.nanoTime(), TheatricalBoost.CONFIG.targetFps);
            }
        }
        if (small > 0) {
            composite();
        }
        if (timing && all > 0) {
            GL30C.glFinish();
            ns += System.nanoTime() - t0;
            timed++;
        }
    }

    private static void composite() {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        main.bindWrite(true);
        Matrix4f inv = new Matrix4f(RenderSystem.getProjectionMatrix()).invert();
        ShaderInstance before = RenderSystem.getShader();
        upscale.setSampler("Beams", tex);
        upscale.setSampler("Depth", SceneDepthCopy.getDepthTextureId());
        set(upscale, "LowSize").set((float) width, (float) height);
        set(upscale, "InvZ").set(inv.m22(), inv.m32(), inv.m23(), inv.m33());
        RenderSystem.setShader(() -> upscale);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        b.vertex(-1, -1, 0).endVertex();
        b.vertex(1, -1, 0).endVertex();
        b.vertex(1, 1, 0).endVertex();
        b.vertex(-1, 1, 0).endVertex();
        BufferUploader.drawWithShader(b.end());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.setShader(() -> before);
    }
}
