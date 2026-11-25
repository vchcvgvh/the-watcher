package com.thewatcher.client.mesh;

import java.util.Arrays;

/**
 * Builds smooth, organic meshes out of lofted tubes (limbs, tendons, claws, teeth) and
 * sculpted ellipsoids (skull, ribcage, joints). Normals are computed from the final,
 * deformed surface so lighting looks smooth instead of blocky.
 *
 * Output: float[] of quads, 9 floats per vertex (x, y, z, u, v, nx, ny, nz, shade), 4 vertices per quad.
 * "shade" is baked ambient occlusion x tint: creases, sockets and mouth corners come out darker.
 * Positions are in pixels (16 = 1 block). Does not depend on Minecraft, so it can be unit-tested
 * and exported outside the game.
 */
public final class MeshBuilder {
    public static final int STRIDE = 9;

    /** Which cell of the generated 3x2 texture atlas a surface samples. */
    public enum Swatch {
        SKIN(0f, 0f), BONE(1f / 3f, 0f), HAIR(2f / 3f, 0f),
        FLESH(0f, 0.5f), EYE(1f / 3f, 0.5f), SCALP(2f / 3f, 0.5f);
        public final float u0, v0;
        Swatch(float u0, float v0) { this.u0 = u0; this.v0 = v0; }
    }

    /** Sculpting: given a unit direction from the centre, return per-axis radius multipliers. */
    @FunctionalInterface
    public interface Deform {
        V apply(V dir);
    }

    private float[] data = new float[8192];
    private int size;

    // Settings applied to the primitives that follow.
    private float tint = 1f, roughAmp = 0f, roughFreq = 1f, aoK = 1.2f;

    /** Darken/brighten everything after this (1 = normal). Used for hair, bruised areas, etc. */
    public MeshBuilder tint(float t) { this.tint = t; return this; }
    /** Lumpy, uneven surface: displacement in pixels and how fine the lumps are. */
    public MeshBuilder rough(float amp, float freq) { this.roughAmp = amp; this.roughFreq = freq; return this; }
    /** Strength of baked ambient occlusion in creases. */
    public MeshBuilder ao(float k) { this.aoK = k; return this; }

    public float[] build() {
        return Arrays.copyOf(data, size);
    }

    // ------------------------------------------------------------------ primitives

    private void vertex(V p, V n, Swatch s, float u, float v) {
        vertex(p, n, s, u, v, tint);
    }

    private void vertex(V p, V n, Swatch s, float u, float v, float shade) {
        if (size + STRIDE > data.length) data = Arrays.copyOf(data, data.length * 2);
        u = Math.max(0f, Math.min(1f, u));
        v = Math.max(0f, Math.min(1f, v));
        data[size++] = p.x();
        data[size++] = p.y();
        data[size++] = p.z();
        data[size++] = s.u0 + (0.01f + u * 0.98f) / 3f;
        data[size++] = s.v0 + (0.01f + v * 0.98f) / 2f;
        data[size++] = n.x();
        data[size++] = n.y();
        data[size++] = n.z();
        data[size++] = shade;
    }

    /** Surface from a grid of points. Columns wrap around (P[i][cols] duplicates P[i][0]). */
    private void grid(V[][] p, V[][] approx, Swatch s) {
        int rows = p.length - 1, cols = p[0].length - 1;

        // 1. Organic surface: push every vertex in/out with 3D noise (same noise for shared positions -> no cracks).
        if (roughAmp > 0f) {
            for (int i = 0; i <= rows; i++) {
                for (int j = 0; j < cols; j++) {
                    V q = p[i][j];
                    float n = noise3(q.x() * roughFreq, q.y() * roughFreq, q.z() * roughFreq) * 0.65f
                            + noise3(q.x() * roughFreq * 2.7f + 17f, q.y() * roughFreq * 2.7f, q.z() * roughFreq * 2.7f) * 0.35f;
                    p[i][j] = q.add(approx[i][j].mul(roughAmp * (n * 2f - 1f)));
                }
                p[i][cols] = p[i][0];
            }
        }

        // 2. Smooth normals from the final surface.
        V[][] n = new V[rows + 1][cols + 1];
        for (int i = 0; i <= rows; i++) {
            for (int j = 0; j <= cols; j++) {
                int jn = j == cols ? 1 : j + 1;
                int jp = j == 0 ? cols - 1 : j - 1;
                V around = p[i][jn].sub(p[i][jp]);
                V along = p[Math.min(rows, i + 1)][j].sub(p[Math.max(0, i - 1)][j]);
                V nn = along.cross(around);
                if (nn.len() < 1.0e-5f) {
                    nn = approx[i][j];
                } else {
                    nn = nn.norm();
                    if (nn.dot(approx[i][j]) < 0) nn = nn.mul(-1f);
                }
                n[i][j] = nn;
            }
        }

        // 3. Baked ambient occlusion from local concavity: dents (sockets, creases, between ribs) go dark.
        float[][] shade = new float[rows + 1][cols + 1];
        for (int i = 0; i <= rows; i++) {
            for (int j = 0; j <= cols; j++) {
                int jn = j == cols ? 1 : j + 1;
                int jp = j == 0 ? cols - 1 : j - 1;
                V a = p[i][jn], b = p[i][jp], c = p[Math.min(rows, i + 1)][j], d = p[Math.max(0, i - 1)][j];
                V avg = a.add(b).add(c).add(d).mul(0.25f).sub(p[i][j]);
                float edge = (a.sub(p[i][j]).len() + b.sub(p[i][j]).len() + c.sub(p[i][j]).len() + d.sub(p[i][j]).len()) * 0.25f;
                float cav = edge < 1.0e-5f ? 0f : avg.dot(n[i][j]) / edge;
                float ao = 1f - aoK * Math.min(0.75f, Math.max(0f, cav * 3.2f)) + 0.08f * Math.min(1f, Math.max(0f, -cav * 3f));
                shade[i][j] = Math.max(0.08f, ao) * tint;
            }
        }

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                float u0 = (float) j / cols, u1 = (float) (j + 1) / cols;
                float v0 = (float) i / rows, v1 = (float) (i + 1) / rows;
                vertex(p[i][j], n[i][j], s, u0, v0, shade[i][j]);
                vertex(p[i][j + 1], n[i][j + 1], s, u1, v0, shade[i][j + 1]);
                vertex(p[i + 1][j + 1], n[i + 1][j + 1], s, u1, v1, shade[i + 1][j + 1]);
                vertex(p[i + 1][j], n[i + 1][j], s, u0, v1, shade[i + 1][j]);
            }
        }
    }

    /** Simple tapered tube a->b, both ends capped, 10 sides. */
    public MeshBuilder tube(V a, V b, float r0, float r1, Swatch s) {
        return tube(a, b, r0, r1, s, 10, 5, 0f, 1f, 1f, null, true, true);
    }

    /**
     * Lofted tube along a->b.
     * @param bulge  muscle bulge (+) or pinch (-) at the middle, as a fraction of the radius
     * @param ovU    cross-section stretch along {@code hint}
     * @param ovW    cross-section stretch perpendicular to {@code hint}
     */
    public MeshBuilder tube(V a, V b, float r0, float r1, Swatch s, int sides, int rings,
                            float bulge, float ovU, float ovW, V hint, boolean capA, boolean capB) {
        V d = b.sub(a).norm();
        V h = hint != null ? hint : (Math.abs(d.y()) > 0.9f ? V.of(1, 0, 0) : V.of(0, 1, 0));
        V u = h.sub(d.mul(h.dot(d))).norm();
        V w = d.cross(u).norm();

        V[][] p = new V[rings + 1][sides + 1];
        V[][] approx = new V[rings + 1][sides + 1];
        V[] ring0 = new V[sides + 1], ringN = new V[sides + 1];
        for (int i = 0; i <= rings; i++) {
            float t = (float) i / rings;
            V c = V.lerp(a, b, t);
            float r = (r0 + (r1 - r0) * t) * (1f + bulge * (float) Math.sin(Math.PI * t));
            for (int j = 0; j <= sides; j++) {
                double ang = 2 * Math.PI * (j % sides) / sides;
                float cos = (float) Math.cos(ang), sin = (float) Math.sin(ang);
                V off = u.mul(cos * r * ovU).add(w.mul(sin * r * ovW));
                p[i][j] = c.add(off);
                approx[i][j] = u.mul(cos / ovU).add(w.mul(sin / ovW)).norm();
            }
        }
        System.arraycopy(p[0], 0, ring0, 0, sides + 1);
        System.arraycopy(p[rings], 0, ringN, 0, sides + 1);
        grid(p, approx, s);
        if (capA) cap(ring0, a, d.mul(-1f), s);
        if (capB && r1 > 0.02f) cap(ringN, b, d, s);
        return this;
    }

    private void cap(V[] ring, V center, V normal, Swatch s) {
        for (int j = 0; j < ring.length - 1; j++) {
            vertex(ring[j], normal, s, 0.5f, 0.5f);
            vertex(ring[j + 1], normal, s, 0.55f, 0.5f);
            vertex(center, normal, s, 0.52f, 0.55f);
            vertex(center, normal, s, 0.52f, 0.55f);
        }
    }

    /** A pointed cone: claws, teeth. */
    public MeshBuilder cone(V base, V tip, float r, Swatch s) {
        float ra = roughAmp;
        roughAmp = 0f;
        tube(base, tip, r, 0.0f, s, 7, 3, 0f, 1f, 1f, null, true, false);
        roughAmp = ra;
        return this;
    }

    /**
     * Flat, double-sided strip following a path: a hair card. Width runs perpendicular to the path and to
     * the direction away from {@code center}, so cards lie along the skull and face outwards when hanging.
     * The HAIR texture has transparent gaps between strands, so each card reads as a lock of fine hair.
     */
    public MeshBuilder ribbon(V[] path, float w0, float w1, V center, Swatch s, float uA, float uB,
                              float shadeRoot, float shadeTip) {
        int n = path.length;
        V[] left = new V[n], right = new V[n], nor = new V[n];
        for (int i = 0; i < n; i++) {
            V t = path[Math.min(n - 1, i + 1)].sub(path[Math.max(0, i - 1)]).norm();
            V out = path[i].sub(center).norm();
            V side = t.cross(out);
            if (side.len() < 1.0e-4f) side = V.of(1, 0, 0);
            side = side.norm();
            float w = (w0 + (w1 - w0) * i / (n - 1)) * 0.5f;
            left[i] = path[i].sub(side.mul(w));
            right[i] = path[i].add(side.mul(w));
            nor[i] = side.cross(t).norm();
            if (nor[i].dot(out) < 0) nor[i] = nor[i].mul(-1f);
        }
        for (int i = 0; i < n - 1; i++) {
            float v0 = (float) i / (n - 1), v1 = (float) (i + 1) / (n - 1);
            float s0 = (shadeRoot + (shadeTip - shadeRoot) * v0) * tint;
            float s1 = (shadeRoot + (shadeTip - shadeRoot) * v1) * tint;
            vertex(left[i], nor[i], s, uA, v0, s0);
            vertex(right[i], nor[i], s, uB, v0, s0);
            vertex(right[i + 1], nor[i + 1], s, uB, v1, s1);
            vertex(left[i + 1], nor[i + 1], s, uA, v1, s1);
        }
        return this;
    }

    /** Tube following a curved path (hair, sinew). Uses parallel-transport frames so it doesn't twist. */
    public MeshBuilder loft(V[] path, float r0, float r1, int sides, Swatch s) {
        int rings = path.length - 1;
        V[][] p = new V[rings + 1][sides + 1];
        V[][] approx = new V[rings + 1][sides + 1];
        V t0 = path[1].sub(path[0]).norm();
        V u = (Math.abs(t0.y()) > 0.9f ? V.of(1, 0, 0) : V.of(0, 1, 0));
        u = u.sub(t0.mul(u.dot(t0))).norm();
        for (int i = 0; i <= rings; i++) {
            V t = path[Math.min(rings, i + 1)].sub(path[Math.max(0, i - 1)]).norm();
            u = u.sub(t.mul(u.dot(t))).norm();
            V w = t.cross(u).norm();
            float r = r0 + (r1 - r0) * i / rings;
            for (int j = 0; j <= sides; j++) {
                double ang = 2 * Math.PI * (j % sides) / sides;
                V off = u.mul((float) Math.cos(ang)).add(w.mul((float) Math.sin(ang)));
                p[i][j] = path[i].add(off.mul(r));
                approx[i][j] = off;
            }
        }
        float ra = roughAmp;
        roughAmp = 0f;
        grid(p, approx, s);
        roughAmp = ra;
        return this;
    }

    public MeshBuilder ellipsoid(V c, float rx, float ry, float rz, Swatch s) {
        return ellipsoid(c, rx, ry, rz, 8, 12, s, null);
    }

    /** Ellipsoid with optional sculpting. lat = rings top-to-bottom, lon = segments around. */
    public MeshBuilder ellipsoid(V c, float rx, float ry, float rz, int lat, int lon, Swatch s, Deform f) {
        V radii = V.of(rx, ry, rz);
        V[][] p = new V[lat + 1][lon + 1];
        V[][] approx = new V[lat + 1][lon + 1];
        for (int i = 0; i <= lat; i++) {
            double th = Math.PI * i / lat;
            for (int j = 0; j <= lon; j++) {
                double ph = 2 * Math.PI * (j % lon) / lon;
                V dir = V.of(Math.sin(th) * Math.cos(ph), -Math.cos(th), Math.sin(th) * Math.sin(ph));
                V m = f == null ? V.of(1, 1, 1) : f.apply(dir);
                p[i][j] = c.add(dir.mul(radii).mul(m));
                approx[i][j] = V.of(dir.x() / rx, dir.y() / ry, dir.z() / rz).norm();
            }
        }
        grid(p, approx, s);
        return this;
    }

    // 3D value noise for surface lumps.
    private static float hash3(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1274126177;
        h = (h ^ (h >>> 13)) * 1103515245;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (float) 0xFFFFFF;
    }

    public static float noise3(float x, float y, float z) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y), zi = (int) Math.floor(z);
        float fx = x - xi, fy = y - yi, fz = z - zi;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        fz = fz * fz * (3 - 2 * fz);
        float a = lerp(lerp(hash3(xi, yi, zi), hash3(xi + 1, yi, zi), fx), lerp(hash3(xi, yi + 1, zi), hash3(xi + 1, yi + 1, zi), fx), fy);
        float b = lerp(lerp(hash3(xi, yi, zi + 1), hash3(xi + 1, yi, zi + 1), fx), lerp(hash3(xi, yi + 1, zi + 1), hash3(xi + 1, yi + 1, zi + 1), fx), fy);
        return lerp(a, b, fz);
    }

    private static float lerp(float a, float b, float t) { return a + (b - a) * t; }

    /** Smooth gaussian bump on a sphere: 1 at {@code centre}, falling off with angular distance. */
    public static float bump(V dir, V centre, float width) {
        float a = 1f - dir.dot(centre);
        return (float) Math.exp(-(a / width) * (a / width));
    }
}
