package com.cubemind.engine;

import java.util.Random;

public final class Scrambler {
    private Scrambler() {}

    /** Random move sequence with no redundant consecutive moves (same face, or opposite faces in the wrong order). */
    public static int[] random(int length, Random rnd) {
        int[] moves = new int[length];
        int last = -1;
        for (int i = 0; i < length; i++) {
            int m;
            do {
                m = rnd.nextInt(Moves.COUNT);
            } while (!Moves.allowed(last, m));
            moves[i] = m;
            last = m;
        }
        return moves;
    }
}
