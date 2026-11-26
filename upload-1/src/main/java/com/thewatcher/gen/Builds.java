package com.thewatcher.gen;

import java.util.Random;

/**
 * Horror builds that generate in the overworld. Plain code against {@link BlockSink}, so the same builds can be
 * previewed outside the game. (x, y, z) is the centre of the build at ground level (first air block above ground).
 * Everything stays within 15 blocks of the centre, so it always fits in the area world generation lets a feature touch.
 */
public final class Builds {
    private Builds() {}

    public enum Kind { CABIN, SHRINE, GRAVEYARD, WELL, HANGING_TREE, CHAPEL, WATCHTOWER, BURNED_HOUSE, PIT, EFFIGY }

    public static void build(Kind k, BlockSink w, int x, int y, int z, Random r) {
        switch (k) {
            case CABIN -> cabin(w, x, y, z, r);
            case SHRINE -> shrine(w, x, y, z, r);
            case GRAVEYARD -> graveyard(w, x, y, z, r);
            case WELL -> well(w, x, y, z, r);
            case HANGING_TREE -> hangingTree(w, x, y, z, r);
            case CHAPEL -> chapel(w, x, y, z, r);
            case WATCHTOWER -> watchtower(w, x, y, z, r);
            case BURNED_HOUSE -> burnedHouse(w, x, y, z, r);
            case PIT -> pit(w, x, y, z, r);
            case EFFIGY -> effigy(w, x, y, z, r);
        }
    }

    // ------------------------------------------------------------------ helpers

    private static void fill(BlockSink w, int x0, int y0, int z0, int x1, int y1, int z1, B b) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
            for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
                for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) w.set(x, y, z, b);
    }

    /** Solid ground under (x, z) found by looking down from {@code from}; returns the first air y above it. */
    public static int surface(BlockSink w, int x, int from, int z) {
        for (int y = from; y > from - 24; y--) {
            B b = w.get(x, y, z);
            if (b != B.AIR && b != B.WATER) return y + 1;
        }
        return from - 24;
    }

    /** Fills from just under {@code floorY} down to the ground with {@code b}, so nothing floats on slopes. */
    private static void footing(BlockSink w, int x, int floorY, int z, B b) {
        for (int y = floorY - 1; y > floorY - 8; y--) {
            B at = w.get(x, y, z);
            if (at != B.AIR && at != B.WATER && y < floorY - 1) break;
            w.set(x, y, z, b);
        }
    }

    private static boolean chance(Random r, float p) { return r.nextFloat() < p; }

    // ------------------------------------------------------------------ the abandoned cabin

    /**
     * A rotting spruce cabin with a caved-in roof and no door. Inside: a bloodstained bed with a skull on the
     * pillow, a table and chair, a chest with the journal of whoever lived here, and a trail of blood out of
     * the doorway. Cobwebs in the corners. No light at all.
     */
    private static void cabin(BlockSink w, int x, int y, int z, Random r) {
        int hx = 4, hz = 3;
        fill(w, x - hx - 1, y, z - hz - 1, x + hx + 1, y + 7, z + hz + 1, B.AIR);
        for (int i = -hx; i <= hx; i++)
            for (int k = -hz; k <= hz; k++) {
                footing(w, x + i, y, z + k, B.COBBLESTONE);
                boolean edge = Math.abs(i) == hx || Math.abs(k) == hz;
                w.set(x + i, y - 1, z + k, edge ? B.COBBLESTONE : chance(r, 0.12f) ? B.COARSE_DIRT : B.DARK_OAK_PLANKS);   // rotten floor
            }
        for (int h = 0; h <= 3; h++) {
            for (int i = -hx; i <= hx; i++)
                for (int k = -hz; k <= hz; k++) {
                    boolean corner = Math.abs(i) == hx && Math.abs(k) == hz;
                    boolean wall = Math.abs(i) == hx || Math.abs(k) == hz;
                    if (corner) w.set(x + i, y + h, z + k, B.SPRUCE_LOG);
                    else if (wall) w.set(x + i, y + h, z + k, h >= 1 && chance(r, 0.12f) ? B.AIR : B.SPRUCE_PLANKS);
                }
        }
        fill(w, x, y, z - hz, x, y + 1, z - hz, B.AIR);                       // the doorway: the door is gone
        fill(w, x - hx, y + 1, z, x - hx, y + 2, z, B.AIR);                   // windows
        fill(w, x + hx, y + 1, z - 1, x + hx, y + 2, z - 1, B.AIR);
        // gable roof running along x, caved in at one end
        for (int k = 0; k <= hz + 1; k++) {
            int ry = y + 4 + (hz + 1 - k) / 1 - 1;
            for (int i = -hx - 1; i <= hx + 1; i++) {
                boolean collapsed = i > 1 && k < hz && chance(r, 0.75f);
                for (int sgn = -1; sgn <= 1; sgn += 2) {
                    if (k == 0 && sgn == 1) continue;
                    if (collapsed && chance(r, 0.8f)) continue;
                    w.set(x + i, Math.min(ry, y + 4 + hz - k), z + sgn * k, B.DARK_OAK_PLANKS);
                }
            }
        }
        for (int i = -hx + 1; i <= hx - 1; i++) w.set(x + i, y + 3, z, chance(r, 0.25f) ? B.AIR : B.SPRUCE_LOG);  // a sagging beam
        // fallen roof boards on the floor under the hole
        for (int n = 0; n < 5; n++) w.set(x + 2 + r.nextInt(2), y, z - 1 + r.nextInt(3), B.SPRUCE_SLAB);
        // the bed: soaked mattress, a skull on the pillow
        w.set(x - 3, y, z + 2, B.RED_WOOL);
        w.set(x - 2, y, z + 2, B.WHITE_WOOL);
        w.set(x - 1, y, z + 2, B.RED_WOOL);
        w.set(x - 3, y + 1, z + 2, B.SKELETON_SKULL);
        // table, chair, the chest
        w.set(x + 2, y, z + 2, B.SPRUCE_FENCE);
        w.set(x + 2, y + 1, z + 2, B.SPRUCE_SLAB);
        w.set(x + 2, y, z + 1, B.CHAIR_S);
        w.set(x - 3, y, z - 2, B.CHEST);
        // a trail of blood from the bed, across the floor and out of the door
        int bx = x - 2, bz = z + 1;
        while (bz > z - hz - 3) {
            if (w.get(bx, y - 1, bz) != B.AIR) w.set(bx, y, bz, chance(r, 0.3f) ? B.RED_CARPET : B.BLOOD);
            if (bx < x && chance(r, 0.5f)) bx++; else bz--;
        }
        for (int[] c : new int[][]{{-hx + 1, -hz + 1}, {hx - 1, -hz + 1}, {-hx + 1, hz - 1}, {hx - 1, hz - 1}}) {
            w.set(x + c[0], y + 3, z + c[1], B.COBWEB);
            if (chance(r, 0.5f)) w.set(x + c[0], y + 2, z + c[1], B.COBWEB);
        }
        // a sagging porch in front of the doorway, a rocking chair with something sitting in it
        for (int i = -hx; i <= hx; i++)
            for (int k = -hz - 3; k <= -hz - 1; k++) {
                fill(w, x + i, y, z + k, x + i, y + 4, z + k, B.AIR);
                footing(w, x + i, y, z + k, B.SPRUCE_LOG);
                w.set(x + i, y - 1, z + k, chance(r, 0.15f) ? B.AIR : B.SPRUCE_PLANKS);
            }
        for (int i = -hx; i <= hx; i += hx) { fill(w, x + i, y, z - hz - 3, x + i, y + 2, z - hz - 3, B.SPRUCE_FENCE); }
        for (int i = -hx; i <= hx; i++) {
            w.set(x + i, y + 3, z - hz - 3, chance(r, 0.2f) ? B.AIR : B.SPRUCE_SLAB);
            w.set(x + i, y + 3, z - hz - 2, chance(r, 0.25f) ? B.AIR : B.SPRUCE_SLAB);
            if (Math.abs(i) > 1 && i != -hx && i != hx && chance(r, 0.75f)) w.set(x + i, y, z - hz - 3, B.SPRUCE_FENCE);
        }
        w.set(x + 2, y, z - hz - 2, B.CHAIR_N);
        w.set(x + 2, y + 1, z - hz - 2, B.SKELETON_SKULL);
        w.set(x - 3, y + 2, z - hz - 2, B.CHAIN);
        w.set(x - 3, y + 1, z - hz - 2, B.LANTERN_HANGING);
        // the outhouse round the side, door hanging open
        int ox = x + hx + 4, oz = z + 1;
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            fill(w, ox + i, y, oz + k, ox + i, y + 4, oz + k, B.AIR);
            footing(w, ox + i, y, oz + k, B.COBBLESTONE);
            w.set(ox + i, y - 1, oz + k, B.SPRUCE_PLANKS);
            if (Math.abs(i) == 1 || Math.abs(k) == 1) fill(w, ox + i, y, oz + k, ox + i, y + 2, oz + k, B.SPRUCE_PLANKS);
            w.set(ox + i, y + 3, oz + k, B.SPRUCE_SLAB);
        }
        fill(w, ox - 1, y, oz, ox - 1, y + 1, oz, B.AIR);
        w.set(ox, y, oz, B.SPRUCE_SLAB);
        w.set(ox, y + 1, oz + 1, B.COBWEB);
        w.set(ox - 1, y, oz - 1, B.BLOOD);
        // a woodpile against the wall, an axe-less chopping block
        for (int k = -1; k <= 1; k++) { w.set(x - hx - 1, y, z + k, B.DARK_OAK_LOG_X); if (k != 1) w.set(x - hx - 1, y + 1, z + k, B.DARK_OAK_LOG_X); }
        w.set(x - hx - 2, y, z - 2, B.SPRUCE_LOG);
        w.set(x - hx - 2, y, z - 3, B.BLOOD);
        // a fenced garden of dead things
        for (int i = 0; i < 6; i++) for (int k = 0; k < 5; k++) {
            int gx = x - hx - 9 + i, gz = z - 2 + k;
            int gy = surface(w, gx, y + 3, gz);
            if (Math.abs(gy - y) > 2) continue;
            boolean edge = i == 0 || i == 5 || k == 0 || k == 4;
            if (edge) { if (!chance(r, 0.2f)) w.set(gx, gy, gz, B.SPRUCE_FENCE); }
            else { w.set(gx, gy - 1, gz, B.COARSE_DIRT); if (chance(r, 0.6f)) w.set(gx, gy, gz, B.DEAD_BUSH); }
        }
        for (int n = 0; n < 6; n++) {                                           // dead bushes round it
            int dx = r.nextInt(15) - 7, dz = r.nextInt(13) - 6;
            if (Math.abs(dx) > hx || Math.abs(dz) > hz) {
                int sy = surface(w, x + dx, y + 3, z + dz);
                if (Math.abs(sy - y) <= 3) w.set(x + dx, sy, z + dz, B.DEAD_BUSH);
            }
        }
    }

    // ------------------------------------------------------------------ the shrine

    /**
     * A ring of broken deepslate pillars with skulls on them round a black altar; soul fires burning, candles
     * lit, blood running in towards the centre. In the middle, a block of crying obsidian.
     * Stand on it, and it takes you.
     */
    private static void shrine(BlockSink w, int x, int y, int z, Random r) {
        int R = 9;
        for (int i = -R; i <= R; i++)
            for (int k = -R; k <= R; k++) {
                double d = Math.sqrt(i * i + k * k);
                if (d > R + 0.4) continue;
                fill(w, x + i, y, z + k, x + i, y + 6, z + k, B.AIR);
                footing(w, x + i, y, z + k, B.DIRT);
                float n = r.nextFloat();
                w.set(x + i, y - 1, z + k, n < 0.35f ? B.COARSE_DIRT : n < 0.6f ? B.PODZOL : n < 0.75f ? B.SOUL_SOIL : B.GRAVEL);
            }
        for (int p = 0; p < 12; p++) {                                        // outer ring of stakes with skulls on them
            double a = p * Math.PI / 6 + 0.26;
            int px = x + (int) Math.round(Math.cos(a) * 8.4), pz = z + (int) Math.round(Math.sin(a) * 8.4);
            fill(w, px, y, pz, px, y + 1 + (p % 3 == 0 ? 1 : 0), pz, B.DARK_OAK_FENCE);
            w.set(px, y + 2 + (p % 3 == 0 ? 1 : 0), pz, p % 4 == 0 ? B.WITHER_SKULL : B.SKELETON_SKULL);
            if (p % 2 == 1) w.set(px, y, pz + (pz > z ? -1 : 1), B.BLOOD);
        }
        for (int p = 0; p < 8; p++) {                                         // soul fires in a groove at radius 7
            double a = p * Math.PI / 4 + 0.39;
            int px = x + (int) Math.round(Math.cos(a) * 7), pz = z + (int) Math.round(Math.sin(a) * 7);
            w.set(px, y - 1, pz, B.SOUL_SOIL);
            w.set(px, y, pz, B.SOUL_FIRE);
        }
        for (int k = 2; k <= R; k++) if (chance(r, 0.85f)) w.set(x, y - 1, z - k, k % 3 == 0 ? B.BONE_BLOCK : B.GRAVEL);   // a path of bone and gravel in
        for (int p = 0; p < 8; p++) {                                         // the pillars
            double a = p * Math.PI / 4;
            int px = x + (int) Math.round(Math.cos(a) * 5), pz = z + (int) Math.round(Math.sin(a) * 5);
            int h = p % 2 == 0 ? 4 : 2 + r.nextInt(2);
            for (int k = 0; k < h; k++) w.set(px, y + k, pz, chance(r, 0.3f) ? B.CRACKED_DEEPSLATE_BRICKS : B.DEEPSLATE_BRICKS);
            if (p % 2 == 0) {
                w.set(px, y + h, pz, p % 4 == 0 ? B.WITHER_SKULL : B.SKELETON_SKULL);
            } else {
                w.set(px, y + h, pz, B.COBBLED_DEEPSLATE_WALL);
                if (chance(r, 0.6f)) w.set(px, y + h + 1, pz, B.SOUL_LANTERN);
            }
        }
        // the altar: black bricks, candles at the corners, crying obsidian in the middle (with a lodestone
        // under it so the game can tell a shrine from any other crying obsidian)
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) w.set(x + i, y - 1, z + k, B.POLISHED_BLACKSTONE_BRICKS);
        w.set(x, y - 1, z, B.CRYING_OBSIDIAN);
        w.set(x, y - 2, z, B.LODESTONE);
        for (int[] c : new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) w.set(x + c[0], y, z + c[1], B.RED_CANDLE);
        for (int[] c : new int[][]{{-3, -3}, {3, -3}, {-3, 3}, {3, 3}}) {      // soul fires
            w.set(x + c[0], y - 1, z + c[1], B.SOUL_SOIL);
            w.set(x + c[0], y, z + c[1], B.SOUL_FIRE);
        }
        for (int d = 0; d < 4; d++) {                                          // blood running in from four sides
            int dx = d == 0 ? 1 : d == 1 ? -1 : 0, dz = d == 2 ? 1 : d == 3 ? -1 : 0;
            for (int s = 2; s <= 5; s++) if (chance(r, 0.8f)) w.set(x + dx * s, y, z + dz * s, B.BLOOD);
        }
        for (int n = 0; n < 7; n++) {                                          // bones lying around
            int dx = r.nextInt(9) - 4, dz = r.nextInt(9) - 4;
            if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) continue;
            if (w.get(x + dx, y, z + dz) == B.AIR) w.set(x + dx, y, z + dz, chance(r, 0.5f) ? B.SKELETON_SKULL : B.BONE_BLOCK);
        }
    }

    // ------------------------------------------------------------------ the graveyard

    /**
     * A fenced plot of crooked headstones in rows. One grave has been dug up from the inside: the hole is open,
     * the earth thrown out around it, the coffin empty.
     */
    private static void graveyard(BlockSink w, int x, int y, int z, Random r) {
        int hx = 11, hz = 9;
        for (int i = -hx; i <= hx; i++)
            for (int k = -hz; k <= hz; k++) {
                fill(w, x + i, y, z + k, x + i, y + 6, z + k, B.AIR);
                footing(w, x + i, y, z + k, B.DIRT);
                w.set(x + i, y - 1, z + k, chance(r, 0.35f) ? B.PODZOL : chance(r, 0.35f) ? B.COARSE_DIRT : B.GRASS_BLOCK);
                boolean edge = Math.abs(i) == hx || Math.abs(k) == hz;
                if (edge && !(k == -hz && Math.abs(i) <= 1) && !chance(r, 0.12f)) w.set(x + i, y, z + k, B.SPRUCE_FENCE);
            }
        for (int sgn = -1; sgn <= 1; sgn += 2) {                               // gate posts with lanterns
            fill(w, x + sgn * 2, y, z - hz, x + sgn * 2, y + 1, z - hz, B.COBBLESTONE);
            w.set(x + sgn * 2, y + 2, z - hz, B.SOUL_LANTERN);
        }
        // the crypt at the back: iron-barred door, a coffin inside with the lid off
        int cz = z + 4;
        for (int i = -3; i <= 3; i++)
            for (int k = 0; k <= 4; k++) {
                boolean wall = Math.abs(i) == 3 || k == 0 || k == 4;
                w.set(x + i, y - 1, cz + k, B.STONE_BRICKS);
                for (int h = 0; h < 4; h++) if (wall) w.set(x + i, y + h, cz + k, chance(r, 0.2f) ? B.MOSSY_STONE_BRICKS : chance(r, 0.15f) ? B.CRACKED_STONE_BRICKS : B.STONE_BRICKS);
                w.set(x + i, y + 4, cz + k, Math.abs(i) == 3 && (k == 0 || k == 4) ? B.CHISELED_STONE_BRICKS : B.STONE_BRICK_SLAB);
            }
        fill(w, x, y, cz, x, y + 1, cz, B.IRON_BARS);
        w.set(x - 1, y + 2, cz, B.CHISELED_STONE_BRICKS); w.set(x + 1, y + 2, cz, B.CHISELED_STONE_BRICKS);
        w.set(x, y + 3, cz, B.SKELETON_SKULL);
        w.set(x, y, cz + 2, B.SPRUCE_SLAB); w.set(x, y, cz + 3, B.SPRUCE_SLAB);
        w.set(x, y + 1, cz + 3, B.SKELETON_SKULL);
        w.set(x - 2, y, cz + 1, B.RED_CANDLE); w.set(x + 2, y, cz + 3, B.RED_CANDLE);
        w.set(x - 2, y + 3, cz + 3, B.COBWEB); w.set(x + 2, y + 3, cz + 1, B.COBWEB);
        w.set(x + 1, y, cz + 1, B.BLOOD); w.set(x, y, cz + 1, B.BLOOD);
        // rows of graves; two have been dug up from the inside
        int[][] graves = {{-8, -6}, {-4, -6}, {0, -6}, {4, -6}, {8, -6}, {-8, -2}, {-4, -2}, {0, -2}, {4, -2}, {8, -2}, {-8, 2}, {-4, 2}, {4, 2}, {8, 2}};
        int open1 = r.nextInt(graves.length), open2 = (open1 + 5 + r.nextInt(5)) % graves.length;
        for (int g = 0; g < graves.length; g++) {
            int gx = x + graves[g][0], gz = z + graves[g][1];
            B stone = chance(r, 0.5f) ? B.STONE_BRICK_WALL : chance(r, 0.5f) ? B.COBBLED_DEEPSLATE_WALL : B.MOSSY_COBBLESTONE;
            w.set(gx, y, gz - 1, stone);
            if (stone != B.MOSSY_COBBLESTONE && chance(r, 0.5f)) w.set(gx, y + 1, gz - 1, stone);
            if (chance(r, 0.25f)) w.set(gx, y + (w.get(gx, y + 1, gz - 1) == B.AIR ? 1 : 2), gz - 1, B.COBWEB);
            if (chance(r, 0.3f)) w.set(gx + 1, y, gz - 1, B.RED_CANDLE);
            if (g == open1 || g == open2) {
                fill(w, gx, y - 3, gz, gx, y - 1, gz + 1, B.AIR);
                w.set(gx, y - 4, gz, B.SPRUCE_SLAB);
                w.set(gx, y - 4, gz + 1, B.SPRUCE_SLAB);
                w.set(gx, y - 3, gz + 1, B.BONE_BLOCK);
                w.set(gx + 1, y, gz, B.COARSE_DIRT);
                w.set(gx + 1, y, gz + 1, B.COARSE_DIRT);
                w.set(gx - 1, y, gz + 1, B.COARSE_DIRT);
                w.set(gx + 1, y + 1, gz + 1, B.SKELETON_SKULL);
                for (int t = 2; t <= 5; t++) if (chance(r, 0.75f)) w.set(gx + (t > 3 ? 1 : 0), y, gz + t, B.BLOOD);   // it walked away
            } else {
                w.set(gx, y - 1, gz, B.COARSE_DIRT);
                w.set(gx, y - 1, gz + 1, B.COARSE_DIRT);
            }
        }
        hangingTree(w, x - hx + 2, y, z + hz - 2, r, 6, true);
        hangingTree(w, x + hx - 2, y, z - hz + 2, r, 4, false);
    }

    // ------------------------------------------------------------------ the well

    /** An old stone well with a chain hanging into it. It goes down a very long way. Something is at the bottom. */
    private static void well(BlockSink w, int x, int y, int z, Random r) {
        for (int i = -2; i <= 2; i++)
            for (int k = -2; k <= 2; k++) {
                fill(w, x + i, y, z + k, x + i, y + 4, z + k, B.AIR);
                footing(w, x + i, y, z + k, B.COBBLESTONE);
            }
        int depth = 18;
        for (int d = 1; d <= depth + 2; d++)                                   // the shaft, lined with stone
            for (int i = -2; i <= 2; i++)
                for (int k = -2; k <= 2; k++) {
                    boolean inner = Math.abs(i) <= 1 && Math.abs(k) <= 1;
                    if (Math.abs(i) == 2 && Math.abs(k) == 2) continue;
                    w.set(x + i, y - d, z + k, inner ? (d > depth ? B.WATER : B.AIR)
                            : chance(r, 0.3f) ? B.MOSSY_STONE_BRICKS : chance(r, 0.3f) ? B.CRACKED_STONE_BRICKS : B.STONE_BRICKS);
                }
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) w.set(x + i, y - depth - 3, z + k, B.MUD);
        w.set(x + 1, y - depth + 2, z - 1, B.SKELETON_SKULL);                 // on a ledge, looking up
        w.set(x + 1, y - depth + 1, z - 1, B.STONE_BRICKS);
        for (int i = -2; i <= 2; i++)                                          // the rim
            for (int k = -2; k <= 2; k++) {
                if (Math.abs(i) <= 1 && Math.abs(k) <= 1) continue;
                if (Math.abs(i) == 2 && Math.abs(k) == 2) continue;
                w.set(x + i, y, z + k, chance(r, 0.5f) ? B.MOSSY_COBBLESTONE : B.COBBLESTONE);
            }
        fill(w, x - 2, y + 1, z, x - 2, y + 2, z, B.SPRUCE_FENCE);
        fill(w, x + 2, y + 1, z, x + 2, y + 2, z, B.SPRUCE_FENCE);
        fill(w, x - 2, y + 3, z, x + 2, y + 3, z, B.SPRUCE_SLAB);
        fill(w, x, y - 4, z, x, y + 2, z, B.CHAIN);
        w.set(x - 1, y + 1, z - 2, B.BLOOD);                                  // handprint on the rim
    }

    // ------------------------------------------------------------------ the hanging tree

    private static void hangingTree(BlockSink w, int x, int y, int z, Random r) {
        for (int i = -3; i <= 3; i++)
            for (int k = -3; k <= 3; k++)
                if (i * i + k * k <= 10) {
                    footing(w, x + i, y, z + k, B.DIRT);
                    w.set(x + i, y - 1, z + k, chance(r, 0.5f) ? B.COARSE_DIRT : B.PODZOL);
                }
        hangingTree(w, x, y, z, r, 7, true);
        for (int n = 0; n < 5; n++) {
            int dx = r.nextInt(7) - 3, dz = r.nextInt(7) - 3;
            if (dx == 0 && dz == 0) continue;
            if (w.get(x + dx, y, z + dz) == B.AIR) w.set(x + dx, y, z + dz, chance(r, 0.4f) ? B.BONE_BLOCK : B.DEAD_BUSH);
        }
    }

    /** A dead black tree; with {@code hangings}, chains swing from its branches with skulls on the ends. */
    private static void hangingTree(BlockSink w, int x, int y, int z, Random r, int height, boolean hangings) {
        fill(w, x, y, z, x, y + height, z, B.DARK_OAK_LOG);
        w.set(x + 1, y, z, B.BONE_BLOCK_X);                                   // roots
        w.set(x, y, z - 1, B.BONE_BLOCK_Z);
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int b = 0; b < 3; b++) {
            int[] d = dirs[(b + r.nextInt(4)) % 4];
            int by = y + height - 2 - b + (b == 0 ? 1 : 0);
            int len = 2 + r.nextInt(2);
            for (int s = 1; s <= len; s++) w.set(x + d[0] * s, by + (s == len ? 1 : 0), z + d[1] * s, d[0] != 0 ? B.DARK_OAK_LOG_X : B.DARK_OAK_LOG_Z);
            if (hangings && b < 2) {
                int ex = x + d[0] * (len - 1), ez = z + d[1] * (len - 1);
                int drop = 2 + r.nextInt(2);
                for (int c = 1; c <= drop; c++) w.set(ex, by - c, ez, B.CHAIN);
                w.set(ex, by - drop - 1, ez, B.SKELETON_SKULL);
                w.set(ex, y, ez, B.BLOOD);
            }
            if (chance(r, 0.5f)) w.set(x + d[0], by + 1, z + d[1], B.COBWEB);
        }
    }

    // ------------------------------------------------------------------ the chapel

    /**
     * An abandoned stone chapel with a bell tower. Broken red and black stained glass, rows of pews with skulls
     * sitting in them, a stained aisle up to a black altar, and an inverted cross. Two soul lanterns hang on
     * chains from the roof. The bell is still up there.
     */
    private static void chapel(BlockSink w, int x, int y, int z, Random r) {
        int hx = 5, zf = z + 10, zb = z - 7;                                   // nave: x +-5, z from -7 (altar end) to +10 (door)
        for (int i = -hx - 1; i <= hx + 1; i++)
            for (int k = zb - 6; k <= zf + 1; k++) {
                fill(w, x + i, y, k, x + i, y + 14, k, B.AIR);
                footing(w, x + i, y, k, B.COBBLESTONE);
                w.set(x + i, y - 1, k, chance(r, 0.25f) ? B.MOSSY_STONE_BRICKS : chance(r, 0.2f) ? B.CRACKED_STONE_BRICKS : B.STONE_BRICKS);
            }
        for (int h = 0; h <= 6; h++)
            for (int i = -hx; i <= hx; i++)
                for (int k = zb; k <= zf; k++) {
                    if (Math.abs(i) != hx && k != zf && k != zb) continue;
                    B b = chance(r, 0.22f) ? B.MOSSY_STONE_BRICKS : chance(r, 0.15f) ? B.CRACKED_STONE_BRICKS : B.STONE_BRICKS;
                    if (h >= 2 && chance(r, 0.05f)) b = B.AIR;
                    w.set(x + i, y + h, k, b);
                }
        for (int k = zb + 2; k <= zf - 1; k += 4)                               // buttresses
            for (int sgn = -1; sgn <= 1; sgn += 2) fill(w, x + sgn * (hx + 1), y, k, x + sgn * (hx + 1), y + 4, k, B.COBBLESTONE);
        for (int k = zb + 3; k <= zf - 3; k += 4)                               // tall stained-glass windows, some smashed
            for (int sgn = -1; sgn <= 1; sgn += 2)
                for (int h = 2; h <= 4; h++)
                    w.set(x + sgn * hx, y + h, k, chance(r, 0.3f) ? B.AIR : (h + k) % 2 == 0 ? B.RED_GLASS : B.BLACK_GLASS);
        fill(w, x - 1, y, zf, x + 1, y + 3, zf, B.AIR);                          // the doorway
        w.set(x, y + 4, zf, B.CHISELED_STONE_BRICKS);
        w.set(x, y + 5, zf, B.RED_GLASS);
        for (int k = 0; k <= hx + 1; k++)                                       // pitched roof, holes in it
            for (int kk = zb - 1; kk <= zf + 1; kk++)
                for (int sgn = -1; sgn <= 1; sgn += 2) {
                    if (k == 0 && sgn == 1) continue;
                    if (chance(r, 0.1f)) continue;
                    w.set(x + sgn * (hx + 1 - k), y + 6 + k, kk, B.DARK_OAK_PLANKS);
                }
        for (int k = 1; k <= hx; k++) { w.set(x - (hx - k), y + 6 + k, zf, B.STONE_BRICKS); w.set(x + (hx - k), y + 6 + k, zf, B.STONE_BRICKS); }
        // aisle and pews (stairs facing the altar), skulls sitting in some of them
        for (int k = zb + 4; k <= zf - 1; k++) w.set(x, y, k, chance(r, 0.3f) ? B.BLOOD : B.RED_CARPET);
        for (int k = zb + 5; k <= zf - 3; k += 2)
            for (int sgn = -1; sgn <= 1; sgn += 2)
                for (int i = 2; i <= 4; i++) {
                    if (chance(r, 0.15f)) continue;
                    w.set(x + sgn * i, y, k, B.CHAIR_S);
                    if (chance(r, 0.12f)) w.set(x + sgn * i, y + 1, k, B.SKELETON_SKULL);
                }
        // the altar, candles, and the cross hung upside down
        for (int i = -2; i <= 2; i++) { w.set(x + i, y, zb + 2, B.POLISHED_BLACKSTONE_BRICKS); w.set(x + i, y, zb + 3, B.POLISHED_BLACKSTONE_BRICKS); }
        w.set(x - 2, y + 1, zb + 2, B.RED_CANDLE); w.set(x + 2, y + 1, zb + 2, B.RED_CANDLE); w.set(x, y + 1, zb + 3, B.SKELETON_SKULL);
        fill(w, x, y + 1, zb + 1, x, y + 5, zb + 1, B.DARK_OAK_LOG);
        fill(w, x - 1, y + 2, zb + 1, x + 1, y + 2, zb + 1, B.DARK_OAK_LOG_X);
        for (int k = zb + 2; k <= zb + 5; k++) if (chance(r, 0.7f)) w.set(x + (r.nextInt(3) - 1), y, k + 2, B.BLOOD);
        for (int[] c : new int[][]{{-hx + 1, zb + 1}, {hx - 1, zb + 1}, {-hx + 1, zf - 1}, {hx - 1, zf - 1}}) {
            w.set(x + c[0], y + 6, c[1], B.COBWEB); w.set(x + c[0], y + 5, c[1], B.COBWEB);
        }
        for (int k : new int[]{z - 1, z + 5}) { fill(w, x, y + 8, k, x, y + 10, k, B.CHAIN); w.set(x, y + 7, k, B.SOUL_LANTERN_HANGING); }
        // the bell tower, behind the altar, with the bell still in it
        int tz0 = zb - 5, tz1 = zb - 1;
        for (int h = 0; h <= 17; h++)
            for (int i = -2; i <= 2; i++)
                for (int k = tz0; k <= tz1; k++) {
                    boolean wall = Math.abs(i) == 2 || k == tz0 || k == tz1;
                    if (!wall) { w.set(x + i, y + h, k, B.AIR); continue; }
                    boolean arch = h >= 14 && h <= 16 && (Math.abs(i) <= 0 || k == tz0 + 2);
                    w.set(x + i, y + h, k, arch ? B.AIR : chance(r, 0.2f) ? B.MOSSY_STONE_BRICKS : B.STONE_BRICKS);
                }
        fill(w, x - 1, y, zb, x + 1, y + 3, zb, B.AIR);                          // through behind the altar
        fill(w, x - 1, y, tz1, x + 1, y + 3, tz1, B.AIR);
        for (int i = -1; i <= 1; i++) for (int k = tz0 + 1; k <= tz1 - 1; k++) w.set(x + i, y + 13, k, B.DARK_OAK_PLANKS);
        w.set(x, y + 13, tz0 + 2, B.DARK_OAK_PLANKS);
        w.set(x, y + 14, tz0 + 2, B.BELL);
        fill(w, x, y + 1, tz0 + 2, x, y + 12, tz0 + 2, B.CHAIN);              // the bell rope, gone to chain
        for (int lvl = 0; lvl <= 3; lvl++)                                      // pyramid roof
            for (int i = -3 + lvl; i <= 3 - lvl; i++)
                for (int k = tz0 - 1 + lvl; k <= tz1 + 1 - lvl; k++)
                    if (Math.abs(i) == 3 - lvl || k == tz0 - 1 + lvl || k == tz1 + 1 - lvl || lvl == 3) w.set(x + i, y + 18 + lvl, k, B.DARK_OAK_PLANKS);
        fill(w, x, y + 22, tz0 + 2, x, y + 23, tz0 + 2, B.DARK_OAK_FENCE);
        w.set(x, y + 24, tz0 + 2, B.WITHER_SKULL);
    }

    // ------------------------------------------------------------------ the watchtower

    /**
     * A tall round stone tower. A spiral staircase winds up inside it, past arrow-slit windows, to a lookout at the
     * top: a chair facing out over the trees, someone still sitting in it. Whoever kept watch here, kept watching.
     */
    private static void watchtower(BlockSink w, int x, int y, int z, Random r) {
        int H = 24;
        double R = 4.2;
        for (int i = -5; i <= 5; i++)
            for (int k = -5; k <= 5; k++) {
                double d = Math.sqrt(i * i + k * k);
                if (d > R + 0.5) continue;
                fill(w, x + i, y, z + k, x + i, y + H + 4, z + k, B.AIR);
                footing(w, x + i, y, z + k, B.COBBLESTONE);
                w.set(x + i, y - 1, z + k, B.COBBLESTONE);
                for (int h = 0; h <= H; h++) {
                    if (d > R - 1.0) {
                        boolean slit = (h % 6 == 3) && (Math.abs(i) == 0 || Math.abs(k) == 0) && d > R - 0.6;
                        w.set(x + i, y + h, z + k, slit ? B.AIR : chance(r, 0.25f) ? B.MOSSY_COBBLESTONE : chance(r, 0.25f) ? B.STONE_BRICKS : B.COBBLESTONE);
                    }
                }
            }
        fill(w, x, y, z - 4, x, y + 1, z - 4, B.AIR);                              // doorway
        fill(w, x, y, z - 5, x, y + 1, z - 5, B.AIR);
        // spiral staircase of half slabs, climbing half a block per step
        for (int s = 0; s < H * 2; s++) {
            double a = s * Math.PI / 6;
            int sx = x + (int) Math.round(Math.cos(a) * 2.2), sz = z + (int) Math.round(Math.sin(a) * 2.2);
            int h = s / 2;
            w.set(sx, y + h, sz, s % 2 == 0 ? B.SPRUCE_SLAB : B.SPRUCE_SLAB_TOP);
            if (chance(r, 0.04f)) w.set(sx, y + h + 1, sz, B.COBWEB);
        }
        fill(w, x, y, z, x, y + H - 1, z, B.SPRUCE_LOG);                         // the central post
        // lookout floor, battlements
        for (int i = -5; i <= 5; i++)
            for (int k = -5; k <= 5; k++) {
                double d = Math.sqrt(i * i + k * k);
                if (d > R + 0.9) continue;
                w.set(x + i, y + H, z + k, B.SPRUCE_PLANKS);
                if (d > R) w.set(x + i, y + H + 1, z + k, ((i + k) & 1) == 0 ? B.COBBLESTONE : B.STONE_BRICK_SLAB);
            }
        for (int s = H * 2 - 4; s < H * 2; s++) {                               // the hatch where the stairs come up
            double a = s * Math.PI / 6;
            w.set(x + (int) Math.round(Math.cos(a) * 2.2), y + H, z + (int) Math.round(Math.sin(a) * 2.2), B.AIR);
        }
        w.set(x - 3, y + H + 1, z, B.CHAIR_E);                                   // the watcher's chair, facing out
        w.set(x - 3, y + H + 2, z, B.SKELETON_SKULL);
        w.set(x + 1, y + H + 1, z + 2, B.CHEST);
        w.set(x - 2, y + H + 1, z + 2, B.SOUL_LANTERN);
        w.set(x, y + H + 1, z - 1, B.BLOOD);
        fill(w, x + 3, y + H + 2, z + 3, x + 3, y + H + 5, z + 3, B.DARK_OAK_FENCE);   // a pole with something on it
        w.set(x + 3, y + H + 6, z + 3, B.SKELETON_SKULL);
        for (int n = 0; n < 4; n++) w.set(x + (r.nextBoolean() ? 1 : -1), y, z + (r.nextBoolean() ? 1 : -1), B.BONE_BLOCK);
    }

    // ------------------------------------------------------------------ the burned house

    /**
     * A two-storey house that burned down. Charred black walls, half of them fallen, scorched beams across the
     * open sky, ash on the floor, and the remains of the family where they fell. Somewhere inside it's still
     * smouldering.
     */
    private static void burnedHouse(BlockSink w, int x, int y, int z, Random r) {
        int hx = 6, hz = 5;
        for (int i = -hx - 4; i <= hx + 4; i++)                                // scorched ground around it
            for (int k = -hz - 4; k <= hz + 4; k++) {
                double d = Math.sqrt(i * i * 0.7 + k * k);
                if (d > 10.5) continue;
                fill(w, x + i, y, z + k, x + i, y + 10, z + k, B.AIR);
                footing(w, x + i, y, z + k, B.DIRT);
                float n = r.nextFloat();
                w.set(x + i, y - 1, z + k, n < 0.3f ? B.COARSE_DIRT : n < 0.5f ? B.SOUL_SOIL : n < 0.7f ? B.GRAVEL : B.PODZOL);
            }
        for (int i = -hx; i <= hx; i++)
            for (int k = -hz; k <= hz; k++) {
                w.set(x + i, y - 1, z + k, chance(r, 0.3f) ? B.BLACKSTONE : chance(r, 0.3f) ? B.GRAVEL : B.COBBLESTONE);
                boolean wall = Math.abs(i) == hx || Math.abs(k) == hz;
                if (!wall) continue;
                boolean corner = Math.abs(i) == hx && Math.abs(k) == hz;
                // how much of this bit of wall survived: more on the west side, almost nothing on the east
                int top = corner ? 7 + r.nextInt(2) : Math.max(0, (int) (6 - (i + hx) * 0.45f + r.nextInt(3) - 1));
                for (int h = 0; h < top; h++) {
                    B b = h == 0 ? B.COBBLESTONE : corner ? B.COAL_BLOCK : chance(r, 0.4f) ? B.COAL_BLOCK : chance(r, 0.5f) ? B.BLACKSTONE : B.DARK_OAK_PLANKS;
                    w.set(x + i, y + h, z + k, b);
                }
            }
        fill(w, x - 1, y, z - hz, x, y + 2, z - hz, B.AIR);                     // where the door was
        for (int k = -hz + 2; k <= hz - 2; k += 2) {                            // a few charred beams still spanning across
            int span = hx - 1 - r.nextInt(4);
            for (int i = -hx; i <= -hx + span; i++) w.set(x + i, y + 5, z + k, B.DARK_OAK_LOG_X);
        }
        for (int i = -hx + 1; i <= 0; i++) for (int k = -hz + 1; k <= hz - 1; k++) if (chance(r, 0.35f)) w.set(x + i, y + 4, z + k, B.SPRUCE_SLAB_TOP);   // what's left of the upstairs
        // chimney, standing on its own
        fill(w, x - hx, y, z + 2, x - hx, y + 10, z + 2, B.COBBLESTONE);
        fill(w, x - hx, y, z + 3, x - hx, y + 9, z + 3, B.COBBLESTONE);
        w.set(x - hx + 1, y, z + 2, B.CAMPFIRE);                                // still smouldering
        // the remains: where they fell
        int[][] bodies = {{-3, 1}, {-2, 2}, {2, -2}, {1, 3}};
        for (int[] b : bodies) {
            w.set(x + b[0], y, z + b[1], B.BONE_BLOCK_X);
            w.set(x + b[0] + 1, y, z + b[1], B.SKELETON_SKULL);
        }
        w.set(x - 4, y, z - 3, B.COAL_BLOCK); w.set(x - 3, y, z - 3, B.COAL_BLOCK);     // a burnt-out bed
        w.set(x + 3, y, z + 3, B.CHEST);
        for (int n = 0; n < 14; n++) {                                          // ash and rubble
            int i = r.nextInt(hx * 2 - 1) - hx + 1, k = r.nextInt(hz * 2 - 1) - hz + 1;
            if (w.get(x + i, y, z + k) == B.AIR) w.set(x + i, y, z + k, chance(r, 0.5f) ? B.GRAVEL : chance(r, 0.5f) ? B.BLACKSTONE : B.SPRUCE_SLAB);
        }
        for (int n = 0; n < 8; n++) {
            int i = r.nextInt(19) - 9, k = r.nextInt(15) - 7;
            if ((Math.abs(i) > hx || Math.abs(k) > hz) && w.get(x + i, y, z + k) == B.AIR) w.set(x + i, y, z + k, B.DEAD_BUSH);
        }
    }

    // ------------------------------------------------------------------ the pit

    /**
     * A round black pit, forty blocks deep, fenced with stakes and skulls. A beam spans it with chains hanging
     * down into the dark, skulls on the ends. At the very bottom, on a heap of bones, a soul fire is burning.
     */
    private static void pit(BlockSink w, int x, int y, int z, Random r) {
        double R = 6.5;
        int depth = 40;
        for (int i = -10; i <= 10; i++)
            for (int k = -10; k <= 10; k++) {
                double d = Math.sqrt(i * i + k * k);
                if (d > 10.4) continue;
                fill(w, x + i, y, z + k, x + i, y + 6, z + k, B.AIR);
                footing(w, x + i, y, z + k, B.DIRT);
                if (d > R + 1.2) {
                    float n = r.nextFloat();
                    w.set(x + i, y - 1, z + k, n < 0.4f ? B.COARSE_DIRT : n < 0.7f ? B.PODZOL : B.GRAVEL);
                    continue;
                }
                for (int h = 1; h <= depth; h++) {
                    if (d <= R) w.set(x + i, y - h, z + k, h >= depth - 1 ? B.SOUL_SAND : B.AIR);
                    else w.set(x + i, y - h, z + k, chance(r, 0.3f) ? B.COBBLED_DEEPSLATE : chance(r, 0.3f) ? B.DEEPSLATE : B.POLISHED_DEEPSLATE);
                }
                if (d > R) w.set(x + i, y - 1, z + k, B.COBBLED_DEEPSLATE);
                if (d <= R) w.set(x + i, y - 1, z + k, B.AIR);
            }
        for (int p = 0; p < 16; p++) {                                          // stakes round the edge
            double a = p * Math.PI / 8;
            int px = x + (int) Math.round(Math.cos(a) * (R + 1.6)), pz = z + (int) Math.round(Math.sin(a) * (R + 1.6));
            fill(w, px, y, pz, px, y + 1, pz, B.DARK_OAK_FENCE);
            if (p % 2 == 0) w.set(px, y + 2, pz, B.SKELETON_SKULL);
            else if (p % 4 == 1) w.set(px, y + 2, pz, B.RED_CANDLE);
        }
        // a beam across it on two posts, with chains hanging into the dark
        for (int sgn = -1; sgn <= 1; sgn += 2) fill(w, x + sgn * 9, y, z, x + sgn * 9, y + 4, z, B.DARK_OAK_LOG);
        for (int i = -9; i <= 9; i++) w.set(x + i, y + 5, z, B.DARK_OAK_LOG_X);
        for (int i = -5; i <= 5; i += 2) {
            int len = 6 + r.nextInt(14);
            fill(w, x + i, y + 4 - len, z, x + i, y + 4, z, B.CHAIN);
            w.set(x + i, y + 3 - len, z, chance(r, 0.6f) ? B.SKELETON_SKULL : B.SOUL_LANTERN_HANGING);
        }
        // the bottom: a heap of bones and a soul fire burning on it
        for (int i = -3; i <= 3; i++)
            for (int k = -3; k <= 3; k++) {
                int hgt = Math.max(0, 2 - (Math.abs(i) + Math.abs(k)) / 2);
                for (int h = 0; h < hgt; h++) w.set(x + i, y - depth + 1 + h, z + k, chance(r, 0.3f) ? B.SKELETON_SKULL : B.BONE_BLOCK);
            }
        w.set(x, y - depth + 2, z, B.SOUL_SOIL);
        w.set(x, y - depth + 3, z, B.SOUL_FIRE);
        for (int n = 0; n < 6; n++) w.set(x + r.nextInt(9) - 4, y - depth + 1, z + r.nextInt(9) - 4, B.SOUL_FIRE);
        for (int n = 0; n < 10; n++) {                                          // claw marks of blood down the inside
            double a = r.nextDouble() * Math.PI * 2;
            int px = x + (int) Math.round(Math.cos(a) * (R + 0.6)), pz = z + (int) Math.round(Math.sin(a) * (R + 0.6));
            int start = 1 + r.nextInt(6);
            for (int h = start; h < start + 3 + r.nextInt(5); h++) w.set(px, y - h, pz, B.RED_GLASS);
        }
    }

    // ------------------------------------------------------------------ the effigy

    /**
     * A huge figure of the Watcher, lashed together out of black logs, twenty-two blocks tall: long thin legs,
     * arms hanging down to its knees, a head of black stone with eyes that glow. Around its feet, offerings:
     * candles, skulls, bones, and a ring of stakes.
     */
    private static void effigy(BlockSink w, int x, int y, int z, Random r) {
        for (int i = -9; i <= 9; i++)
            for (int k = -9; k <= 9; k++) {
                if (i * i + k * k > 81) continue;
                fill(w, x + i, y, z + k, x + i, y + 25, z + k, B.AIR);
                footing(w, x + i, y, z + k, B.DIRT);
                w.set(x + i, y - 1, z + k, chance(r, 0.4f) ? B.COARSE_DIRT : chance(r, 0.4f) ? B.PODZOL : B.SOUL_SOIL);
            }
        // legs
        for (int sgn = -1; sgn <= 1; sgn += 2) {
            fill(w, x + sgn * 2, y, z, x + sgn * 2, y + 9, z, B.DARK_OAK_LOG);
            w.set(x + sgn * 2, y, z - 1, B.DARK_OAK_LOG_Z);                    // feet
            w.set(x + sgn * 3, y + 3, z, B.DARK_OAK_FENCE);                    // lashings
        }
        fill(w, x - 2, y + 10, z, x + 2, y + 10, z, B.DARK_OAK_LOG_X);            // hips
        // a thin ribcage of a torso
        for (int h = 11; h <= 16; h++) {
            int half = h >= 14 ? 2 : 1;
            w.set(x - half, y + h, z, B.DARK_OAK_LOG); w.set(x + half, y + h, z, B.DARK_OAK_LOG);
            if (h % 2 == 0) fill(w, x - half, y + h, z, x + half, y + h, z, B.DARK_OAK_LOG_X);
            w.set(x, y + h, z, B.DARK_OAK_LOG);
        }
        fill(w, x - 4, y + 17, z, x + 4, y + 17, z, B.DARK_OAK_LOG_X);            // shoulders
        // arms hanging to its knees, claws of fence
        for (int sgn = -1; sgn <= 1; sgn += 2) {
            fill(w, x + sgn * 4, y + 5, z, x + sgn * 4, y + 16, z, B.DARK_OAK_LOG);
            fill(w, x + sgn * 4, y + 2, z - 1, x + sgn * 4, y + 4, z - 1, B.DARK_OAK_FENCE);
            fill(w, x + sgn * 5, y + 2, z, x + sgn * 5, y + 4, z, B.DARK_OAK_FENCE);
        }
        w.set(x, y + 18, z, B.DARK_OAK_LOG);                                    // neck
        // the head: black stone, eyes that glow, a mouth of bone teeth
        for (int i = -1; i <= 1; i++)
            for (int h = 19; h <= 21; h++)
                for (int k = -1; k <= 1; k++) w.set(x + i, y + h, z + k, B.BLACK_CONCRETE);
        w.set(x - 1, y + 21, z - 2, B.MAGMA_BLOCK); w.set(x + 1, y + 21, z - 2, B.MAGMA_BLOCK);
        w.set(x - 1, y + 19, z - 2, B.BONE_BLOCK); w.set(x, y + 19, z - 2, B.BONE_BLOCK); w.set(x + 1, y + 19, z - 2, B.BONE_BLOCK);
        for (int i = -2; i <= 2; i++) if (i != 0) fill(w, x + i, y + 15, z + 2, x + i, y + 21, z + 2, B.CHAIN);   // hair: hanging chains
        // offerings round its feet, and a ring of stakes
        for (int p = 0; p < 10; p++) {
            double a = p * Math.PI / 5;
            int px = x + (int) Math.round(Math.cos(a) * 7.5), pz = z + (int) Math.round(Math.sin(a) * 7.5);
            fill(w, px, y, pz, px, y + 1, pz, B.DARK_OAK_FENCE);
            w.set(px, y + 2, pz, p % 2 == 0 ? B.SKELETON_SKULL : B.RED_CANDLE);
        }
        for (int n = 0; n < 14; n++) {
            int i = r.nextInt(11) - 5, k = r.nextInt(11) - 5;
            if (w.get(x + i, y, z + k) != B.AIR) continue;
            float c = r.nextFloat();
            w.set(x + i, y, z + k, c < 0.35f ? B.RED_CANDLE : c < 0.6f ? B.SKELETON_SKULL : c < 0.8f ? B.BONE_BLOCK : B.BLOOD);
        }
        w.set(x, y - 1, z - 3, B.SOUL_SOIL); w.set(x, y, z - 3, B.SOUL_FIRE);
    }
}
