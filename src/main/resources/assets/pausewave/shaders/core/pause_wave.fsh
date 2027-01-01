#version 330
// Adapted from Uranium 0.1.2+test5 for Fabric. See NOTICE.

// A scene-colored front sweeps from the horizon to the player along the real depth of the world, and leaves it almost black.
// On the way back it runs from the player outwards. One full-screen pass over a copy of the world without hand and HUD.

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

layout(std140) uniform Wave {
    vec3 CamRight; float MaxDist;
    vec3 CamUp; float CellSize;
    vec3 CamForward; float WaveTime;
    vec2 TanHalfFov; vec2 ScreenSize2;
    vec2 DepthRow; float Pausing; float Opacity;
};
in vec2 texCoord;

out vec4 fragColor;

const float DARK = .025;    // what is left of the world behind a menu

float hash(vec2 p) {
    p = fract(p * vec2(.1031, .1130));
    p += dot(p, p.yx + 33.33);
    return fract((p.x + p.y) * p.x);
}

vec2 place(vec2 p) {
    return p;
}

// The middle of a pixel. Without this many places lie exactly between two of them, and every graphics card chooses another one.
vec2 middle(vec2 cells) {
    return place((floor(cells * CellSize) + .5) / ScreenSize2);
}

// 1 = at the camera, 0 = as far as one can see. In the sky it depends on how high one looks.
float nearness(vec2 cells) {
    vec2 p = cells * CellSize / ScreenSize2 * 2. - 1.;
    vec3 d = CamForward + CamRight * p.x * TanHalfFov.x + CamUp * p.y * TanHalfFov.y;
    float z = textureLod(Sampler1, middle(cells), 0.).r;
    // Reverse depth clears the sky to zero and flips the projection coefficient's sign.
    if (DepthRow.y > 0. ? z <= 0. : z >= 1.) {
        return .8 * clamp(abs(normalize(d).y) * 1.25, 0., 1.);
    }

    z = z * 2. - 1.;
    float v = DepthRow.y / (z + DepthRow.x);
    return 1. - clamp(log(max(v * length(d), 1.3) / 1.3) / log(MaxDist), 0., .97);
}

void paintWave() {
    vec2 id = floor(texCoord * ScreenSize2 / CellSize);
    vec3 raw = textureLod(Sampler0, place(texCoord), 0.).rgb;
    vec3 c = vec3(0.);
    for (int i = 0; i < 4; i++) {
        c += textureLod(Sampler0, middle(id + vec2(i & 1, i >> 1) * .5 + .25), 0.).rgb * .25;
    }

    // Each wave cell takes its hue from the four world samples above.
    // Lift shadows without amplifying noise in nearly black pixels.
    float peak = max(max(c.r, c.g), c.b);
    vec3 tint = (c + .018) / (peak + .018);
    vec3 crest = mix(tint, vec3(1.), .16);
    float n = nearness(id + .5);
    if (Pausing > 0.) {
        float s = WaveTime - .26 * (sqrt(.36 + 1.6 * n) - .6) / .8;     // seconds since the front passed
        if (s < 0.) {
            fragColor = vec4(mix(raw, crest, .72 * exp(s * 45.)), 1.);  // glow just ahead of it
            return;
        }

        float r = hash(id);
        float glow = exp(-s * (r > .996 ? 6. : 10.)) * (.8 + r * .35);
        float edge = exp(-s * 60.);
        float brightness = min(1., (.42 + .56 * peak) * glow + .65 * edge);
        vec3 trail = mix(tint, crest, edge) * brightness;
        fragColor = vec4(c * DARK + trail * (1. - DARK), 1.);
    } else {
        float s = WaveTime - .15 * (1. - n);
        fragColor = s < 0. ? vec4(c * DARK, 1.) : vec4(mix(raw, crest, .85 * exp(-s * 32.)), 1.);
    }
}

void main() {
    paintWave();
    fragColor.a = Opacity;
}
