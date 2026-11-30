#version 150

uniform sampler2D Beams;
uniform sampler2D Depth;
uniform vec2 LowSize;
uniform vec4 InvZ;

in vec2 uv;
out vec4 fragColor;

// distance from the camera plane, in blocks
float dist(vec2 p) {
    float z = texture(Depth, p).r * 2.0 - 1.0;
    return abs((InvZ.x * z + InvZ.y) / (InvZ.z * z + InvZ.w));
}

// Each pixel takes its light from the small picture's pixels at about its own depth, so the edge of
// something in front of a beam stays sharp. A 4x4 footprint also averages out the beams' dither.
void main() {
    float d = dist(uv);
    vec2 p = uv * LowSize - 0.5;
    vec2 base = floor(p);
    vec2 f = p - base;
    vec3 sum = vec3(0.0);
    float weight = 0.0;
    vec3 nearest = vec3(0.0);
    float best = 1.0e9;
    for (int y = -1; y <= 2; y++) {
        for (int x = -1; x <= 2; x++) {
            ivec2 t = clamp(ivec2(base) + ivec2(x, y), ivec2(0), ivec2(LowSize) - 1);
            vec3 c = texelFetch(Beams, t, 0).rgb;
            float diff = abs(d - dist((vec2(t) + 0.5) / LowSize)) / max(d, 0.5);
            vec2 o = (vec2(x, y) - f) * 0.5;
            vec2 k = max(vec2(0.0), 1.0 - abs(o));
            float w = k.x * k.y * exp(-diff * 40.0);
            sum += c * w;
            weight += w;
            float n = diff + 0.01 * dot(o, o);
            if (n < best) {
                best = n;
                nearest = c;
            }
        }
    }
    vec3 c = weight > 1.0e-3 ? sum / weight : nearest;
    if (max(c.r, max(c.g, c.b)) < 0.001) discard;
    fragColor = vec4(c, 1.0);
}
