package com.cubemind.engine;

import java.util.Arrays;

/**
 * Move tables for the 3x3x3 cube on a 54-sticker representation.
 *
 * Sticker index = face * 9 + row * 3 + col, faces ordered U R F D L B, each face read
 * row by row as seen from outside the cube (standard cube-net layout).
 * Tables are generated from 3D geometry (rotate every sticker of a layer by -90 degrees
 * about the face normal = clockwise seen from outside), so no hand-typed permutations.
 *
 * Move index = face * 3 + power, power 0 = clockwise quarter turn, 1 = half turn, 2 = counter-clockwise.
 * PERM[m][j] = i means: after the move, sticker j holds what sticker i held before.
 */
public final class Moves {
    public static final String FACES = "URFDLB";
    public static final int COUNT = 18;
    public static final String[] NAMES = new String[COUNT];
    public static final int[][] PERM = new int[COUNT][54];

    private static final int[][] NORMALS = {{0, 1, 0}, {1, 0, 0}, {0, 0, 1}, {0, -1, 0}, {-1, 0, 0}, {0, 0, -1}};
    private static final int[] INDEX = new int[27 * 6];

    static {
        Arrays.fill(INDEX, -1);
        int[][] pos = new int[54][];
        int[] face = new int[54];
        for (int f = 0; f < 6; f++)
            for (int r = 0; r < 3; r++)
                for (int c = 0; c < 3; c++) {
                    int i = f * 9 + r * 3 + c;
                    pos[i] = position(f, r, c);
                    face[i] = f;
                    INDEX[key(pos[i], f)] = i;
                }
        for (int f = 0; f < 6; f++) {
            int[] n = NORMALS[f];
            int[] p1 = new int[54];
            for (int i = 0; i < 54; i++) {
                if (dot(pos[i], n) == 1) {
                    int[] np = rotate(n, pos[i]);
                    int nf = faceOf(rotate(n, NORMALS[face[i]]));
                    p1[INDEX[key(np, nf)]] = i;
                } else {
                    p1[i] = i;
                }
            }
            int[] p2 = new int[54], p3 = new int[54];
            for (int j = 0; j < 54; j++) p2[j] = p1[p1[j]];
            for (int j = 0; j < 54; j++) p3[j] = p2[p1[j]];
            PERM[f * 3] = p1;
            PERM[f * 3 + 1] = p2;
            PERM[f * 3 + 2] = p3;
            NAMES[f * 3] = String.valueOf(FACES.charAt(f));
            NAMES[f * 3 + 1] = FACES.charAt(f) + "2";
            NAMES[f * 3 + 2] = FACES.charAt(f) + "'";
        }
    }

    private Moves() {}

    /** Cubie coordinates (x right, y up, z towards the viewer of F) of the sticker at face/row/col. */
    private static int[] position(int face, int r, int c) {
        return switch (face) {
            case 0 -> new int[]{c - 1, 1, r - 1};
            case 1 -> new int[]{1, 1 - r, 1 - c};
            case 2 -> new int[]{c - 1, 1 - r, 1};
            case 3 -> new int[]{c - 1, -1, 1 - r};
            case 4 -> new int[]{-1, 1 - r, c - 1};
            default -> new int[]{1 - c, 1 - r, -1};
        };
    }

    private static int dot(int[] a, int[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    /** Rotation of v by -90 degrees about unit axis n: n(n.v) - n x v. */
    private static int[] rotate(int[] n, int[] v) {
        int d = dot(n, v);
        int cx = n[1] * v[2] - n[2] * v[1];
        int cy = n[2] * v[0] - n[0] * v[2];
        int cz = n[0] * v[1] - n[1] * v[0];
        return new int[]{n[0] * d - cx, n[1] * d - cy, n[2] * d - cz};
    }

    private static int key(int[] pos, int face) {
        return (((pos[0] + 1) * 3 + (pos[1] + 1)) * 3 + (pos[2] + 1)) * 6 + face;
    }

    /** Face index (0..5) of a unit normal vector. */
    static int faceOf(int[] n) {
        for (int f = 0; f < 6; f++) if (Arrays.equals(NORMALS[f], n)) return f;
        throw new IllegalStateException("not a face normal");
    }

    /** Sticker index for the sticker on cubie position pos whose normal points at face. */
    static int stickerIndex(int[] pos, int face) {
        return INDEX[key(pos, face)];
    }

    /** Pruning rule shared by all solvers: no same face twice, and opposite faces only in one order. */
    public static boolean allowed(int last, int move) {
        if (last < 0) return true;
        int f = move / 3, lf = last / 3;
        if (f == lf) return false;
        return !(f == (lf + 3) % 6 && f < lf);
    }

    public static int[] parse(String algorithm) {
        if (algorithm == null || algorithm.isBlank()) return new int[0];
        String[] tokens = algorithm.trim().split("\\s+");
        int[] result = new int[tokens.length];
        for (int k = 0; k < tokens.length; k++) result[k] = parseMove(tokens[k]);
        return result;
    }

    public static int parseMove(String token) {
        int f = FACES.indexOf(token.charAt(0));
        if (f < 0 || token.length() > 2) throw new IllegalArgumentException("Invalid move: '" + token + "'");
        int power = 0;
        if (token.length() == 2) {
            char c = token.charAt(1);
            if (c == '2') power = 1;
            else if (c == '\'') power = 2;
            else throw new IllegalArgumentException("Invalid move: '" + token + "'");
        }
        return f * 3 + power;
    }

    public static String format(int[] moves, int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(NAMES[moves[i]]);
        }
        return sb.toString();
    }

    public static String format(int[] moves) {
        return format(moves, moves.length);
    }

    public static int[] inverse(int[] moves) {
        int[] inv = new int[moves.length];
        for (int i = 0; i < moves.length; i++) {
            int m = moves[moves.length - 1 - i];
            inv[i] = (m / 3) * 3 + (2 - m % 3);
        }
        return inv;
    }
}
