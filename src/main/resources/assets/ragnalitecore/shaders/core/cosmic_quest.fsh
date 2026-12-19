#version 150

#define M_PI 3.1415926535897932384626433832795

const int cosmiccount = 10;
const int cosmicoutof = 25;
const int uvtiles = 32;
const float starSize = 0.1;

uniform sampler2D Sampler0;
uniform float time;
uniform vec2 size;
uniform vec2 scrollOffset;
uniform vec2 scrollSize;
uniform float zoom;
uniform mat2 cosmicuvs[cosmiccount];

in vec2 texCoord0;

out vec4 fragColor;

void main() {
    float safeZoom = max(abs(zoom), 0.001);
    vec2 safeScrollSize = max(abs(scrollSize), vec2(1.0));
    vec2 mapPosition = (texCoord0 * size - size * 0.5 + scrollOffset) / safeZoom;
    vec2 mapUv = mapPosition / safeScrollSize;

    vec3 color = vec3(0.0);
    float coverage = 0.0;

    for (int i = 0; i < 16; i++) {
        int mult = 16 - i;
        int j = i + 7;
        float rand1 = float(j * j * 4321 + j * 8) * 2.0;
        int k = j + 1;
        float rand2 = float(k * k * k * 239 + k * 37) * 3.6;
        float layerScale = float(mult) * 0.5 + 2.75;
        float phase = time * (2.0 * M_PI / 100.0) + float(i) * 0.7;
        float drift = 0.08 * (0.75 + 0.25 * float(mult) / 16.0);
        vec2 starUv = mapUv * vec2(layerScale, layerScale * 0.6)
            + vec2(cos(phase), sin(phase)) * drift;
        float u = starUv.x;
        float v = starUv.y;

        int tu = int(mod(floor(u * float(uvtiles)), float(uvtiles)));
        int tv = int(mod(floor(v * float(uvtiles)), float(uvtiles)));
        int position = ((171 * tu) + (489 * tv) + (303 * (i + 31)) + 17209) ^ 10;
        int symbol = int(mod(float(position), float(cosmicoutof)));

        if (symbol >= 0 && symbol < cosmiccount) {
            float angle = fract(sin(dot(vec3(float(tu), float(tv), float(i)), vec3(12.9898, 78.233, 37.719))) * 43758.5453) * 2.0 * M_PI;
            float c = cos(angle);
            float s = sin(angle);
            vec2 localUv = (fract(starUv * float(uvtiles)) - 0.5) / starSize;
            vec2 iconUv = mat2(c, -s, s, c) * localUv + 0.5;
            if (any(lessThan(iconUv, vec2(0.0))) || any(greaterThan(iconUv, vec2(1.0)))) {
                continue;
            }

            vec2 uv0 = cosmicuvs[symbol][0];
            vec2 uv1 = cosmicuvs[symbol][1];
            vec2 cosmicTex = mix(uv0, uv1, iconUv);
            vec4 icon = texture(Sampler0, cosmicTex);
            float alpha = clamp(icon.r * (0.5 + 1.0 / float(mult)), 0.0, 1.0);

            vec3 iconColor = vec3(
                mod(rand1, 29.0) / 29.0 * 0.3 + 0.4,
                mod(rand2, 35.0) / 35.0 * 0.4 + 0.6,
                mod(rand1, 17.0) / 17.0 * 0.3 + 0.7
            );
            color = iconColor * alpha + color * (1.0 - alpha);
            coverage = alpha + coverage * (1.0 - alpha);
        }
    }

    if (coverage == 0.0) {
        discard;
    }
    fragColor = vec4(color / coverage, coverage);
}
