#version 330

#moj_import <minecraft:globals.glsl>

// Time vortex seen from inside the tunnel (see VortexTunnelMesh).
// texCoord0.x = angle around the axis (0..1, wraps), texCoord0.y = distance along it (0 = door, 1 = far end).
// GameTime runs 0..1 over 24000 ticks (20 minutes) and then restarts, so every rate below is a whole number
// of turns or noise periods per restart: the motion never jumps.

in vec2 texCoord0;

out vec4 fragColor;

const float TAU = 6.28318530718;
const float PERIOD = 40.0; // noise rows before the pattern repeats along the tunnel

const vec3 DEEP = vec3(0.025, 0.020, 0.140);
const vec3 BLUE = vec3(0.080, 0.260, 0.900);
const vec3 VIOLET = vec3(0.460, 0.160, 0.880);
const vec3 WISP = vec3(0.640, 0.820, 1.000);
const vec3 CORE = vec3(0.820, 0.860, 1.000);

float hash(vec2 cell) {
    vec3 p = fract(vec3(cell.xyx) * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

// Value noise that tiles every `period` cells in both directions.
float noise(vec2 p, vec2 period) {
    vec2 cell = floor(p);
    vec2 f = p - cell;
    f = f * f * (3.0 - 2.0 * f);
    vec2 a = mod(cell, period);
    vec2 b = mod(cell + 1.0, period);
    return mix(
        mix(hash(a), hash(vec2(b.x, a.y)), f.x),
        mix(hash(vec2(a.x, b.y)), hash(b), f.x),
        f.y);
}

// `cells` cells around and `rows` rows along the tunnel; octaves keep both tilings whole.
float clouds(vec2 uv, float cells, float rows, float scroll) {
    vec2 p = vec2(uv.x * cells, uv.y * rows + scroll);
    vec2 period = vec2(cells, PERIOD);
    float sum = 0.0;
    float weight = 0.5;
    for (int i = 0; i < 4; i++) {
        sum += weight * noise(p, period);
        p *= 2.0;
        period *= 2.0;
        weight *= 0.5;
    }
    return sum / 0.9375;
}

void main() {
    float depth = clamp(texCoord0.y, 0.0, 1.0);

    // Two cloud layers twisting opposite ways, both rushing towards the viewer.
    vec2 outer = vec2(texCoord0.x + depth * 2.2 + GameTime * 60.0, depth);
    vec2 inner = vec2(texCoord0.x - depth * 1.3 - GameTime * 36.0, depth);
    float body = clouds(outer, 6.0, 9.0, GameTime * PERIOD * 60.0);
    float veil = clouds(inner, 9.0, 6.0, GameTime * PERIOD * 40.0);

    // Spiral arms, bent by the clouds so they never read as clean stripes.
    float arms = 0.5 + 0.5 * sin(TAU * (outer.x * 3.0 + body * 0.9));

    vec3 color = mix(DEEP, BLUE, smoothstep(0.25, 0.75, body));
    color = mix(color, VIOLET, smoothstep(0.35, 0.80, veil) * 0.75);
    color *= 0.55 + 0.75 * arms;
    color += WISP * pow(smoothstep(0.50, 0.95, body * 0.6 + veil * 0.4 + arms * 0.12), 2.0) * 0.8;

    // Bright core in the distance: a glow that the clouds still break up until close to the end.
    float glow = smoothstep(0.10, 1.0, depth + (body - 0.5) * 0.25);
    color = mix(color, CORE, clamp(glow * 1.15, 0.0, 1.0));

    fragColor = vec4(min(color, vec3(1.0)), 1.0);
}
