#version 330

#moj_import <minecraft:globals.glsl>

// Time vortex seen from inside the tunnel (see VortexTunnelMesh), drawn as chunky pixel art: the pattern is
// evaluated once per tunnel pixel, coloured from a fixed 10-colour palette and moved in steps.
// texCoord0.x = angle around the axis (0..1, wraps), texCoord0.y = distance along it (0 = door, 1 = far end).
// GameTime runs 0..1 over 24000 ticks (20 minutes) and then restarts, so every rate below is a whole number
// of turns or noise periods per restart: the motion never jumps.

in vec2 texCoord0;

out vec4 fragColor;

const float TAU = 6.28318530718;
const float PERIOD = 40.0; // noise rows before the pattern repeats along the tunnel
const float STEPS = 12000.0; // animation steps per GameTime cycle: one every 2 ticks

const float LENGTH = 96.5; // VortexTunnelMesh.END_Z - START_Z
const float EYE = 4.5; // assumed viewer distance behind the tunnel start
const float SCALE = 5.0; // distance at which a pixel is as long as it is wide (tunnel radius)

// Pixels around the tunnel at the door: about 4 per block. Rows are spaced by the log of the distance, which
// keeps pixels square on screen; evenly spaced rows would shrink below a screen pixel and shimmer.
const float PIXELS_AROUND = 128.0;
const float ROWS = PIXELS_AROUND / TAU;

// The dark and bright ends are shared; the middle is blue or violet.
const vec3 DARK[2] = vec3[](vec3(0.035, 0.027, 0.137), vec3(0.063, 0.063, 0.286));
const vec3 BLUE[3] = vec3[](vec3(0.071, 0.133, 0.502), vec3(0.106, 0.239, 0.780), vec3(0.231, 0.451, 0.957));
const vec3 VIOLET[3] = vec3[](vec3(0.180, 0.082, 0.451), vec3(0.333, 0.145, 0.722), vec3(0.533, 0.286, 0.925));
const vec3 LIGHT[2] = vec3[](vec3(0.608, 0.741, 1.000), vec3(0.871, 0.906, 1.000));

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

// `cells` cells around the tunnel; octaves keep both tilings whole.
float clouds(vec2 p, float cells) {
    vec2 period = vec2(cells, PERIOD);
    float sum = 0.0;
    float weight = 0.5;
    for (int i = 0; i < 3; i++) {
        sum += weight * noise(p, period);
        p *= 2.0;
        period *= 2.0;
        weight *= 0.5;
    }
    return sum / 0.875;
}

vec3 palette(int level, bool violet) {
    if (level < 2) {
        return DARK[max(level, 0)];
    }
    if (level < 5) {
        return violet ? VIOLET[level - 2] : BLUE[level - 2];
    }
    return LIGHT[min(level - 5, 1)];
}

void main() {
    // Which tunnel pixel is this? Pixels double in size further in, at rows that are whole in both sizes.
    float row = log((clamp(texCoord0.y, 0.0, 1.0) * LENGTH + EYE) / SCALE) * ROWS;
    float size = row < 28.0 ? 1.0 : row < 44.0 ? 2.0 : row < 56.0 ? 4.0 : 8.0;
    float around = PIXELS_AROUND / size;
    vec2 pixel = vec2(mod(floor(texCoord0.x * around), around), floor(row / size));

    // Everything from here on depends on the pixel only, never on the fragment.
    float angle = (pixel.x + 0.5) / around;
    float along = (pixel.y + 0.5) * size / ROWS; // 0 at the door, about 3 at the far end
    float time = floor(GameTime * STEPS + 0.01) / STEPS;

    // Two cloud layers twisting opposite ways, both rushing towards the viewer.
    float outer = angle + along * 0.42 + time * 60.0;
    float inner = angle - along * 0.25 - time * 36.0;
    float body = clouds(vec2(outer * 6.0, along * 1.6 + time * PERIOD * 36.0), 6.0);
    float veil = clouds(vec2(inner * 5.0, along * 1.3 + time * PERIOD * 24.0), 5.0);

    // Spiral arms, bent by the clouds so they never read as clean stripes.
    float arms = 0.5 + 0.5 * sin(TAU * (outer * 3.0 + body * 0.9));

    float level = 0.2 + smoothstep(0.25, 0.75, body) * 2.6 + arms * 2.2;
    // Bright core in the distance, still broken up by the clouds until close to the end.
    level += smoothstep(1.9, 3.1, along + (body - 0.5) * 0.7) * 5.5;
    // Fixed grain that roughens the edges between colours.
    level += (hash(pixel + size * 17.0) - 0.5) * 0.6;

    fragColor = vec4(palette(int(floor(level)), veil > 0.52), 1.0);
}
