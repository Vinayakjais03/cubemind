package com.cubemind.engine;

import java.util.Arrays;

/**
 * Cubie view of the sticker array: which 3 stickers form each corner, which 2 form each edge,
 * plus decoding (permutation + orientation) and solvability validation.
 * Cubie id == its home position index, so a solved cube has perm[p] == p and ori[p] == 0.
 */
public final class Cubies {
    public static final int[][] CORNERS = new int[8][3];
    public static final int[][] EDGES = new int[12][2];

    private static final int[] CORNER_BY_MASK = new int[64];
    private static final int[] EDGE_BY_MASK = new int[64];
    private static final boolean[] EDGE_IS_MIDDLE = new boolean[12];

    static {
        Arrays.fill(CORNER_BY_MASK, -1);
        Arrays.fill(EDGE_BY_MASK, -1);
        int ci = 0;
        for (int sy : new int[]{1, -1})
            for (int sx : new int[]{1, -1})
                for (int sz : new int[]{1, -1}) {
                    int[] d = {sx, sy, sz};
                    int[] a = {0, sy, 0}, b = {sx, 0, 0}, c = {0, 0, sz};
                    // order (U/D sticker, then the other two clockwise seen from outside the corner)
                    int cross = (a[1] * b[2] - a[2] * b[1]) * d[0] + (a[2] * b[0] - a[0] * b[2]) * d[1]
                            + (a[0] * b[1] - a[1] * b[0]) * d[2];
                    if (cross > 0) { int[] t = b; b = c; c = t; }
                    int[][] ns = {a, b, c};
                    int mask = 0;
                    for (int k = 0; k < 3; k++) {
                        int f = Moves.faceOf(ns[k]);
                        CORNERS[ci][k] = Moves.stickerIndex(d, f);
                        mask |= 1 << f;
                    }
                    CORNER_BY_MASK[mask] = ci++;
                }
        int ei = 0;
        for (int x = -1; x <= 1; x++)
            for (int y = -1; y <= 1; y++)
                for (int z = -1; z <= 1; z++) {
                    int zeros = (x == 0 ? 1 : 0) + (y == 0 ? 1 : 0) + (z == 0 ? 1 : 0);
                    if (zeros != 1) continue;
                    int[] fa, fb;
                    if (y != 0) {
                        fa = new int[]{0, y, 0};
                        fb = x != 0 ? new int[]{x, 0, 0} : new int[]{0, 0, z};
                    } else {
                        fa = new int[]{0, 0, z};
                        fb = new int[]{x, 0, 0};
                    }
                    int[] pos = {x, y, z};
                    int f0 = Moves.faceOf(fa), f1 = Moves.faceOf(fb);
                    EDGES[ei][0] = Moves.stickerIndex(pos, f0);
                    EDGES[ei][1] = Moves.stickerIndex(pos, f1);
                    EDGE_BY_MASK[(1 << f0) | (1 << f1)] = ei;
                    EDGE_IS_MIDDLE[ei] = f0 != 0 && f0 != 3 && f1 != 0 && f1 != 3;
                    ei++;
                }
    }

    private Cubies() {}

    private static boolean isUD(int color) {
        return color == 0 || color == 3;
    }

    /** perm[p] = corner cubie at position p, ori[p] = twist (0..2). Returns false if the stickers are not 8 valid corners. */
    public static boolean decodeCorners(byte[] s, int[] perm, int[] ori) {
        for (int p = 0; p < 8; p++) {
            int c0 = s[CORNERS[p][0]], c1 = s[CORNERS[p][1]], c2 = s[CORNERS[p][2]];
            int id = CORNER_BY_MASK[(1 << c0) | (1 << c1) | (1 << c2)];
            if (id < 0) return false;
            perm[p] = id;
            ori[p] = isUD(c0) ? 0 : isUD(c1) ? 1 : 2;
        }
        return true;
    }

    private static boolean decodeEdges(byte[] s, int[] perm, int[] ori) {
        for (int p = 0; p < 12; p++) {
            int c0 = s[EDGES[p][0]], c1 = s[EDGES[p][1]];
            int id = EDGE_BY_MASK[(1 << c0) | (1 << c1)];
            if (id < 0) return false;
            perm[p] = id;
            boolean good = isUD(c0) || (EDGE_IS_MIDDLE[id] && (c0 == 2 || c0 == 5));
            ori[p] = good ? 0 : 1;
        }
        return true;
    }

    private static int inversions(int[] p) {
        int inv = 0;
        for (int i = 0; i < p.length; i++)
            for (int j = i + 1; j < p.length; j++) if (p[i] > p[j]) inv++;
        return inv;
    }

    private static boolean distinct(int[] p) {
        boolean[] seen = new boolean[p.length];
        for (int v : p) {
            if (seen[v]) return false;
            seen[v] = true;
        }
        return true;
    }

    /** Returns null if the sticker array is a legal, solvable cube, otherwise a reason. */
    public static String validate(byte[] s) {
        if (s.length != 54) return "state must have 54 stickers";
        int[] count = new int[6];
        for (byte b : s) {
            if (b < 0 || b > 5) return "unknown sticker colour";
            count[b]++;
        }
        for (int c : count) if (c != 9) return "each colour must appear exactly 9 times";
        for (int f = 0; f < 6; f++) if (s[f * 9 + 4] != f) return "centre stickers must be U R F D L B";
        int[] cp = new int[8], co = new int[8], ep = new int[12], eo = new int[12];
        if (!decodeCorners(s, cp, co)) return "contains an impossible corner";
        if (!decodeEdges(s, ep, eo)) return "contains an impossible edge";
        if (!distinct(cp)) return "a corner appears twice";
        if (!distinct(ep)) return "an edge appears twice";
        int twist = 0, flip = 0;
        for (int v : co) twist += v;
        for (int v : eo) flip += v;
        if (twist % 3 != 0) return "a single corner is twisted";
        if (flip % 2 != 0) return "a single edge is flipped";
        if ((inversions(cp) & 1) != (inversions(ep) & 1)) return "two pieces are swapped (parity error)";
        return null;
    }
}
