package com.thewatcher.client.mesh;

/**
 * Paints the Watcher's texture in code (no image files). 384x256 atlas of six 128px cells:
 *
 *   SKIN   ash-grey, corpse-like skin: mottling, bruises, veins, wrinkles, pores, dried blood
 *   BONE   yellowed, stained bone with hairline cracks (teeth, claws, exposed ribs)
 *   HAIR   fine wet black strands with transparent gaps and wispy, uneven ends (hair cards)
 *   FLESH  wet raw muscle with fibres and glistening highlights
 *   EYE    a bloodshot, yellowed eyeball with a cloudy grey iris and pinprick pupil
 *   SCALP  dark skin thick with hair roots
 *
 * Returns ARGB pixels, row-major. Independent of Minecraft so it can be previewed outside the game.
 */
public final class TexturePainter {
    private TexturePainter() {}

    public static final int CELL = 128;
    public static final int WIDTH = CELL * 3, HEIGHT = CELL * 2;

    /** @param glow true = the full-bright overlay (only the irises/pupils are visible). */
    public static int[] paint(boolean glow) {
        int[] px = new int[WIDTH * HEIGHT];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                float u = (x % CELL) / (float) CELL, v = (y % CELL) / (float) CELL;
                int cell = (y / CELL) * 3 + (x / CELL);
                int c;
                if (glow) {
                    c = cell == 4 ? eyeGlow(u, v) : 0;
                } else {
                    c = switch (cell) {
                        case 0 -> skin(u, v, x, y);
                        case 1 -> bone(u, v, x, y);
                        case 2 -> hair(u, v, x, y);
                        case 3 -> flesh(u, v, x, y);
                        case 4 -> eye(u, v, x, y);
                        default -> scalp(u, v, x, y);
                    };
                }
                px[y * WIDTH + x] = c;
            }
        }
        return px;
    }

    // ---- eye: (u, v) are the eyeball's sphere coordinates; the front of the eye faces u = 0.75, v = 0.5

    private static float eyeAngle(float u, float v) {
        double th = Math.PI * v, ph = 2 * Math.PI * u;
        double z = Math.sin(th) * Math.sin(ph);
        return (float) Math.acos(Math.max(-1, Math.min(1, -z)));
    }

    private static int eye(float u, float v, int x, int y) {
        float ang = eyeAngle(u, v);
        float[] c;
        if (ang < 0.13f) {
            c = new float[]{18, 16, 14};                                  // pupil
        } else if (ang < 0.47f) {
            float n = fbm(u * 40, v * 20, 40, 21, 3);
            float fib = 0.5f + 0.5f * (float) Math.sin(Math.atan2(v - 0.5f, (u - 0.75f) * 2f) * 40f);
            c = mix(new float[]{120, 128, 130}, new float[]{196, 204, 206}, n * 0.6f + fib * 0.4f); // cloudy iris
            c = mix(c, new float[]{60, 62, 64}, smooth(0.40f, 0.47f, ang));                         // dark limbal ring
        } else {
            float n = fbm(u * 6, v * 6, 6, 22, 3);
            c = mix(new float[]{170, 150, 105}, new float[]{205, 190, 150}, n);                       // yellowed sclera
            float vein = smooth(0.84f, 0.96f, 1f - Math.abs(2f * fbm(u * 10, v * 10, 10, 23, 4) - 1f));
            float edge = smooth(0.6f, 1.6f, ang);
            c = mix(c, new float[]{150, 20, 22}, vein * (0.4f + 0.6f * edge));                      // bloodshot
            c = mix(c, new float[]{120, 40, 35}, edge * 0.5f);
        }
        return rgb(c);
    }

    private static int eyeGlow(float u, float v) {
        float ang = eyeAngle(u, v);
        if (ang < 0.16f) return argb(255, 255, 252, 235);                // burning pupil
        if (ang < 0.47f) {
            int g = (int) (110 * (1f - smooth(0.16f, 0.47f, ang)) + 120);
            return argb(255, g, g, g - 6);                                  // pale, glowing iris
        }
        return 0;
    }

    // ---- hair: strands run along v (root at 0, tip at 1). Transparent between strands.

    private static int hair(float u, float v, int x, int y) {
        float wave = 2.2f * (float) Math.sin(v * 9f + fbm(u * 2, v * 2, 2, 31, 2) * 4f);
        float coord = u * CELL + wave;
        float spacing = 9f;
        int id = (int) Math.floor(coord / spacing);
        float f = coord / spacing - id;
        float core = Math.abs(f - 0.5f) * 2f;                              // 0 at strand centre
        float end = 0.45f + 0.55f * hash(id, 3, 41);                       // strands end at different lengths
        float thick = 0.55f - 0.35f * v;                                   // thinner towards the tip
        boolean onStrand = core < thick && v < end;
        // a few stray flyaway hairs crossing between strands
        float stray = Math.abs(((u * CELL + v * 30f * (hash(0, (int) (v * 4), 42) - 0.5f)) % 23f) - 11.5f);
        if (!onStrand && !(stray < 0.6f && hash(x, 0, 43) > 0.6f && v < 0.9f)) return 0;
        float n = fbm(u * 8, v * 2, 8, 44, 2);
        float[] c = mix(new float[]{10, 8, 8}, new float[]{34, 29, 27}, n);
        if (hash(id, 9, 45) > 0.8f) c = mix(c, new float[]{74, 70, 70}, 0.6f * (1f - core)); // wet sheen
        c = scale(c, 0.8f + 0.3f * (1f - core));
        return rgb(c);
    }

    private static int scalp(float u, float v, int x, int y) {
        float n = fbm(u * 6, v * 6, 6, 51, 3);
        float[] c = mix(new float[]{22, 19, 19}, new float[]{44, 38, 37}, n);
        float lines = 0.5f + 0.5f * (float) Math.sin(u * 220f + fbm(u * 3, v * 3, 3, 52, 2) * 8f);
        c = mix(c, new float[]{8, 7, 7}, smooth(0.5f, 0.9f, lines) * 0.8f);
        if (hash(x, y, 53) > 0.9f) c = scale(c, 0.6f);
        return rgb(c);
    }

    private static int skin(float u, float v, int x, int y) {
        float n = fbm(u * 6, v * 6, 6, 1, 5);
        float[] c = mix(new float[]{40, 37, 40}, new float[]{96, 88, 86}, n);
        // bruising / livor mortis
        float b = smooth(0.55f, 0.75f, fbm(u * 3, v * 3, 3, 2, 3));
        c = mix(c, new float[]{78, 42, 54}, b * 0.6f);
        // veins: thin ridged lines
        float r = 1f - Math.abs(2f * fbm(u * 5, v * 5, 5, 3, 4) - 1f);
        float vein = smooth(0.86f, 0.97f, r);
        c = mix(c, new float[]{16, 9, 22}, vein * 0.85f);
        // stretched, paler skin highlights
        float hi = smooth(0.7f, 0.9f, fbm(u * 10, v * 10, 10, 4, 2));
        c = mix(c, new float[]{128, 118, 112}, hi * 0.35f);
        // fine wrinkles: stretched, cracked skin
        float wr = 1f - Math.abs(2f * fbm(u * 16, v * 4, 16, 14, 3) - 1f);
        c = mix(c, scale(c, 0.55f), smooth(0.9f, 0.98f, wr));
        // necrotic patches
        float nec = smooth(0.66f, 0.8f, fbm(u * 2, v * 2, 2, 15, 4));
        c = mix(c, new float[]{30, 32, 26}, nec * 0.7f);
        // pores and grime
        float h = hash(x, y, 11);
        if (h > 0.93f) c = scale(c, 0.78f);
        if (h < 0.004f) c = new float[]{70, 8, 10};                    // specks of dried blood
        float blood = smooth(0.78f, 0.86f, fbm(u * 4, v * 4, 4, 5, 3));
        c = mix(c, new float[]{48, 6, 8}, blood * 0.8f);
        return rgb(c);
    }

    private static int bone(float u, float v, int x, int y) {
        float n = fbm(u * 6, v * 6, 6, 6, 4);
        float[] c = mix(new float[]{122, 108, 78}, new float[]{204, 192, 160}, n);
        float stain = smooth(0.55f, 0.8f, fbm(u * 3, v * 3, 3, 7, 3));
        c = mix(c, new float[]{72, 56, 38}, stain * 0.75f);
        float crack = smooth(0.94f, 0.99f, 1f - Math.abs(2f * fbm(u * 6, v * 6, 6, 8, 3) - 1f));
        c = mix(c, new float[]{40, 30, 22}, crack);
        if (hash(x, y, 12) > 0.97f) c = scale(c, 0.85f);
        return rgb(c);
    }

    private static int flesh(float u, float v, int x, int y) {
        float n = fbm(u * 5, v * 5, 5, 10, 4);
        float[] c = mix(new float[]{42, 3, 6}, new float[]{132, 16, 22}, n);
        // muscle fibres running along v
        float fib = 0.5f + 0.5f * (float) Math.sin(u * 90f + fbm(u * 4, v * 4, 4, 11, 2) * 12f);
        c = mix(c, new float[]{30, 2, 4}, smooth(0.75f, 1f, fib) * 0.6f);
        // wet glints
        float wet = smooth(0.8f, 0.92f, fbm(u * 8, v * 8, 8, 12, 2));
        c = mix(c, new float[]{196, 92, 92}, wet * 0.55f);
        if (hash(x, y, 13) > 0.985f) c = new float[]{210, 140, 140};
        return rgb(c);
    }

    // ------------------------------------------------------------------ noise

    private static float hash(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (float) 0xFFFFFF;
    }

    /** Tileable value noise (period in cells) so seams don't show where tubes wrap around. */
    private static float noise(float x, float y, int period, int seed) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y);
        float fx = x - xi, fy = y - yi;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        int x0 = Math.floorMod(xi, period), x1 = Math.floorMod(xi + 1, period);
        int y0 = Math.floorMod(yi, period), y1 = Math.floorMod(yi + 1, period);
        float a = hash(x0, y0, seed), b = hash(x1, y0, seed), c = hash(x0, y1, seed), d = hash(x1, y1, seed);
        return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy;
    }

    private static float fbm(float x, float y, int period, int seed, int octaves) {
        float sum = 0, amp = 0.5f, norm = 0;
        for (int o = 0; o < octaves; o++) {
            sum += amp * noise(x, y, period, seed + o * 101);
            norm += amp;
            x *= 2;
            y *= 2;
            period *= 2;
            amp *= 0.5f;
        }
        return sum / norm;
    }

    private static float smooth(float e0, float e1, float x) {
        float t = Math.max(0f, Math.min(1f, (x - e0) / (e1 - e0)));
        return t * t * (3 - 2 * t);
    }

    private static float[] mix(float[] a, float[] b, float t) {
        return new float[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    private static float[] scale(float[] c, float s) {
        return new float[]{c[0] * s, c[1] * s, c[2] * s};
    }

    private static int rgb(float[] c) {
        return rgb((int) c[0], (int) c[1], (int) c[2]);
    }

    private static int rgb(int r, int g, int b) {
        return argb(255, r, g, b);
    }

    private static int argb(int a, int r, int g, int b) {
        r = Math.max(0, Math.min(255, r));
        g = Math.max(0, Math.min(255, g));
        b = Math.max(0, Math.min(255, b));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
