#version 330 core

in vec2 vUV;
out vec4 fragColor;

uniform float iTime;
uniform float iRippleTime;
uniform vec2 iResolution;
uniform int palette;
uniform int previousPalette;
uniform float startTime;

const vec3 PALETTES[9] = vec3[9](
    vec3(0.263, 0, 0.404), vec3(0.58, 0.129, 0.416), vec3(1, 0.149, 0.455),
    vec3(0.498, 0.024, 0.133), vec3(0.839, 0.141, 0.067), vec3(1, 0.518, 0.149),
    vec3(0, 0.157, 0.349), vec3(0, 0.471, 0.6), vec3(0.063, 0.824, 0.459)
);

void main()
{
    vec2 fragCoord = vec2(vUV.x * iResolution.x, vUV.y * iResolution.y);
    float blockPx = 4.0;
    float tileSize = 24.0;
    float scrollX = 8.0;
    float scrollY = 5.0;

    vec2 b = floor(fragCoord / blockPx);
    vec2 cell = b + floor(vec2(iTime * scrollX, iTime * scrollY));

    vec2 snapped = (floor(fragCoord / (blockPx * 2.0)) + 0.5) * (blockPx * 2.0);
    float sweep = (snapped.x + snapped.y) / (iResolution.x + iResolution.y);
    float t = clamp((iTime - startTime) * 2.5, 0.0, 1.0);
    int currentPalette = sweep < t ? palette : previousPalette;

    vec2 group = floor(cell / tileSize);
    vec2 local = mod(cell, tileSize);
    vec2 p = local + 0.5 - tileSize * 0.5;

    float wave = sin((group.x - group.y) * 0.6 + iRippleTime * 1.5);
    float pulse = floor(wave * 1.5 + 0.5);

    bool isSquare = mod(group.x + group.y, 2.0) == 0.0;
    int shade = 0;

    if (isSquare)
    {
        float d = max(abs(p.x), abs(p.y));
        if (d < 8.0)
        {
            shade = d < 5.0 + pulse ? 2 : 1;
        }
    }
    else
    {
        float d = length(p);
        if (d < 8.5)
        {
            shade = d < 5.5 + pulse ? 2 : 1;
        }
    }

    fragColor = vec4(PALETTES[currentPalette * 3 + shade], 1.0);
}