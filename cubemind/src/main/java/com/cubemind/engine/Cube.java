package com.cubemind.engine;

import java.util.Arrays;

/** Immutable 3x3x3 cube state: 54 stickers, value = colour index (0..5 = U R F D L B). */
public final class Cube {
    public static final byte[] SOLVED_STICKERS = new byte[54];

    static {
        for (int i = 0; i < 54; i++) SOLVED_STICKERS[i] = (byte) (i / 9);
    }

    private final byte[] s;

    private Cube(byte[] stickers) {
        this.s = stickers;
    }

    public static Cube solved() {
        return new Cube(SOLVED_STICKERS.clone());
    }

    /** Parse and fully validate a 54-character state such as "UUUUUUUUURRRRRRRRR...". */
    public static Cube fromFacelets(String facelets) {
        if (facelets == null || facelets.length() != 54)
            throw new IllegalArgumentException("Invalid cube: state must be 54 characters of U R F D L B");
        byte[] b = new byte[54];
        for (int i = 0; i < 54; i++) {
            int f = Moves.FACES.indexOf(facelets.charAt(i));
            if (f < 0) throw new IllegalArgumentException("Invalid cube: unknown character '" + facelets.charAt(i) + "'");
            b[i] = (byte) f;
        }
        String err = Cubies.validate(b);
        if (err != null) throw new IllegalArgumentException("Invalid cube: " + err);
        return new Cube(b);
    }

    public byte[] stickers() {
        return s.clone();
    }

    public String toFacelets() {
        char[] c = new char[54];
        for (int i = 0; i < 54; i++) c[i] = Moves.FACES.charAt(s[i]);
        return new String(c);
    }

    public Cube apply(int move) {
        byte[] out = new byte[54];
        applyMove(s, out, move);
        return new Cube(out);
    }

    public Cube apply(int[] moves) {
        Cube c = this;
        for (int m : moves) c = c.apply(m);
        return c;
    }

    public Cube apply(String algorithm) {
        return apply(Moves.parse(algorithm));
    }

    public boolean isSolved() {
        return isSolved(s);
    }

    public static boolean isSolved(byte[] st) {
        return Arrays.equals(st, SOLVED_STICKERS);
    }

    /** Low-level move used inside the search loops: dst = src after move. */
    public static void applyMove(byte[] src, byte[] dst, int move) {
        int[] p = Moves.PERM[move];
        for (int j = 0; j < 54; j++) dst[j] = src[p[j]];
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Cube c && Arrays.equals(s, c.s);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(s);
    }

    @Override
    public String toString() {
        return toFacelets();
    }
}
