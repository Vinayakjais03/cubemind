package com.cubemind.solver;

import com.cubemind.engine.Cube;
import com.cubemind.engine.Cubies;
import com.cubemind.engine.Moves;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Corner pattern database: exact number of moves (half-turn metric) needed to solve just the 8 corners,
 * for all 8! * 3^7 = 88,179,840 corner states, stored as 4 bits each (~44 MB).
 * The corner distance never exceeds the full-cube distance, so it is an admissible IDA* heuristic.
 *
 * Corner state = (permutation rank 0..40319, orientation index 0..2186). Move tables for both
 * coordinates are derived from the sticker move tables by applying each move to the solved cube.
 */
public final class CornerPdb {
    static final int PERMS = 40320;
    static final int ORIS = 2187;
    static final int SIZE = PERMS * ORIS;
    static final int[] PERM_MOVE = new int[PERMS * Moves.COUNT];
    static final int[] ORI_MOVE = new int[ORIS * Moves.COUNT];
    private static final int[][] SRC = new int[Moves.COUNT][8];
    private static final int[][] TWIST = new int[Moves.COUNT][8];

    static {
        for (int m = 0; m < Moves.COUNT; m++) {
            byte[] t = new byte[54];
            Cube.applyMove(Cube.SOLVED_STICKERS, t, m);
            int[] perm = new int[8], ori = new int[8];
            Cubies.decodeCorners(t, perm, ori);
            SRC[m] = perm; // on a solved cube, the cubie now at p is the one that came from position perm[p]
            TWIST[m] = ori;
        }
        int[] p = new int[8], np = new int[8];
        for (int r = 0; r < PERMS; r++) {
            unrank(r, p);
            for (int m = 0; m < Moves.COUNT; m++) {
                for (int q = 0; q < 8; q++) np[q] = p[SRC[m][q]];
                PERM_MOVE[r * Moves.COUNT + m] = rank(np);
            }
        }
        int[] o = new int[8], no = new int[8];
        for (int idx = 0; idx < ORIS; idx++) {
            int sum = 0, v = idx;
            for (int q = 6; q >= 0; q--) {
                o[q] = v % 3;
                v /= 3;
                sum += o[q];
            }
            o[7] = (3 - sum % 3) % 3;
            for (int m = 0; m < Moves.COUNT; m++) {
                for (int q = 0; q < 8; q++) no[q] = (o[SRC[m][q]] + TWIST[m][q]) % 3;
                int e = 0;
                for (int q = 0; q < 7; q++) e = e * 3 + no[q];
                ORI_MOVE[idx * Moves.COUNT + m] = e;
            }
        }
    }

    private final byte[] table;

    private CornerPdb(byte[] table) {
        this.table = table;
    }

    static int rank(int[] p) {
        int r = 0;
        for (int i = 0; i < 8; i++) {
            int c = 0;
            for (int j = i + 1; j < 8; j++) if (p[j] < p[i]) c++;
            r = r * (8 - i) + c;
        }
        return r;
    }

    static void unrank(int r, int[] p) {
        int[] digit = new int[8];
        for (int i = 7; i >= 0; i--) {
            digit[i] = r % (8 - i);
            r /= (8 - i);
        }
        boolean[] used = new boolean[8];
        for (int i = 0; i < 8; i++) {
            int k = digit[i];
            for (int v = 0; v < 8; v++) {
                if (used[v]) continue;
                if (k-- == 0) {
                    p[i] = v;
                    used[v] = true;
                    break;
                }
            }
        }
    }

    /** {permutation index, orientation index} of the corners of a sticker state. */
    static int[] coords(byte[] s) {
        int[] perm = new int[8], ori = new int[8];
        if (!Cubies.decodeCorners(s, perm, ori)) throw new IllegalArgumentException("invalid corners");
        int oi = 0;
        for (int q = 0; q < 7; q++) oi = oi * 3 + ori[q];
        return new int[]{rank(perm), oi};
    }

    private static int get(byte[] t, int i) {
        return (t[i >> 1] >> ((i & 1) << 2)) & 15;
    }

    private static void set(byte[] t, int i, int v) {
        int sh = (i & 1) << 2;
        t[i >> 1] = (byte) ((t[i >> 1] & ~(15 << sh)) | (v << sh));
    }

    /** Lower bound on the number of moves needed to solve the corners. */
    int h(int permIdx, int oriIdx) {
        return get(table, permIdx * ORIS + oriIdx);
    }

    /** Number of corner states at each distance 0..11 (used by the self-check test). */
    public long[] distribution() {
        long[] d = new long[16];
        for (int i = 0; i < SIZE; i++) d[get(table, i)]++;
        return d;
    }

    /** Exact corner distance of a cube state. */
    public int cornerDistance(Cube c) {
        int[] k = coords(c.stickers());
        return h(k[0], k[1]);
    }

    public static CornerPdb build() {
        byte[] t = new byte[(SIZE + 1) / 2];
        Arrays.fill(t, (byte) 0xFF);
        set(t, 0, 0); // solved corners: permutation rank 0, orientation 0
        for (int d = 0; d < 14; d++) {
            long added = 0;
            for (int i = 0; i < SIZE; i++) {
                if (get(t, i) != d) continue;
                int pb = (i / ORIS) * Moves.COUNT, ob = (i % ORIS) * Moves.COUNT;
                for (int m = 0; m < Moves.COUNT; m++) {
                    int ni = PERM_MOVE[pb + m] * ORIS + ORI_MOVE[ob + m];
                    if (get(t, ni) == 15) {
                        set(t, ni, d + 1);
                        added++;
                    }
                }
            }
            if (added == 0) break;
        }
        return new CornerPdb(t);
    }

    /** Loads the table from disk if the file exists and has the right size, otherwise builds (~30-60 s) and saves it. */
    public static CornerPdb loadOrBuild(Path file) {
        try {
            if (Files.exists(file) && Files.size(file) == (SIZE + 1) / 2) return new CornerPdb(Files.readAllBytes(file));
        } catch (IOException ignored) {
            // fall through and rebuild
        }
        CornerPdb pdb = build();
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            Files.write(file, pdb.table);
        } catch (IOException e) {
            System.err.println("Could not cache corner table at " + file + ": " + e.getMessage());
        }
        return pdb;
    }
}
