package dev.tonyd365.theatricalboost;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Makes Extra Lights' beam shader cheaper as it is loaded: the shadow is looked up for every third
 * sample and the haze for every second, and samples too faint to see are skipped. If the shader isn't
 * the one these edits were made for, it is left exactly as it is.
 */
public final class BeamShader {
    private static final String[][] EDITS = {
        {"float shadow = shadowFactor(wposS, BeamOriginW, VoxelCell * 0.5);",
            "if (tbLit == 0) { tbShadow = shadowFactor(wposS, BeamOriginW, VoxelCell * 0.5); }\n        tbLit = (tbLit + 1) % 3;\n        float shadow = tbShadow;"},
        {"    vec3 scattered = vec3(0.0);", "    float tbShadow = 1.0;\n    int tbLit = 0;\n    float haze = 1.0;\n    int tbHaze = 0;\n    vec3 scattered = vec3(0.0);"},
        {"return texture(Sampler4, uv).r;", "return texelFetch(Sampler4, ivec2(int(i.x), int(i.z * VoxelSize + i.y)), 0).r;"},
        {"        float dn = zDist / dRef;", "        if (profile < 0.02) { t += dt; continue; }\n        float dn = zDist / dRef;"},
        {"        float haze = 1.0;", ""},
        {"if (DustAmount > 0.0) {", "if (DustAmount > 0.0 && (tbHaze++ & 1) == 0) {"},
    };

    /** Whether the loaded shader is the cheaper one. */
    public static boolean patched;

    private BeamShader() {
    }

    public static InputStream patch(InputStream in) {
        patched = false;
        byte[] bytes;
        try {
            bytes = in.readAllBytes();
        } catch (IOException e) {
            TheatricalBoost.LOGGER.warn("Can't read the beam shader", e);
            return InputStream.nullInputStream();
        }
        String original = new String(bytes, StandardCharsets.UTF_8);
        String s = original.replace("\r\n", "\n");
        // the declaration inside the loop goes first: the edits below add one of the same text outside it
        for (int k : new int[] {4, 0, 2, 3, 5, 1}) {
            String from = EDITS[k][0];
            int at = s.indexOf(from);
            if (!TheatricalBoost.CONFIG.shader || at < 0 || s.indexOf(from, at + 1) >= 0) {
                if (TheatricalBoost.CONFIG.shader) {
                    TheatricalBoost.LOGGER.warn("Extra Lights' beam shader is a different one; left unchanged (edit {})", k);
                }
                return new ByteArrayInputStream(bytes);
            }
            s = s.substring(0, at) + EDITS[k][1] + s.substring(at + from.length());
        }
        patched = true;
        return new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8));
    }
}
