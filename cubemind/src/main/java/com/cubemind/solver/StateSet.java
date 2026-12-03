package com.cubemind.solver;

/** Open-addressing hash set of cube states, 3 longs per state (48 non-centre stickers x 3 bits). */
final class StateSet {
    private long[] a, b, c;
    private int mask, size;

    StateSet() {
        alloc(1 << 16);
    }

    private void alloc(int cap) {
        a = new long[cap];
        b = new long[cap];
        c = new long[cap];
        mask = cap - 1;
    }

    int size() {
        return size;
    }

    /** Adds the state; returns false if it was already present. */
    boolean add(byte[] s) {
        long ka = 0, kb = 0, kc = 1L << 62; // kc is never 0, so 0 marks an empty slot
        int k = 0;
        for (int i = 0; i < 54; i++) {
            if (i % 9 == 4) continue;
            long col = s[i];
            if (k < 21) ka |= col << (3 * k);
            else if (k < 42) kb |= col << (3 * (k - 21));
            else kc |= col << (3 * (k - 42));
            k++;
        }
        if ((size + 1) * 2 > a.length) grow();
        return insert(ka, kb, kc);
    }

    private static int hash(long ka, long kb, long kc) {
        long x = ka * 0x9E3779B97F4A7C15L ^ kb * 0xC2B2AE3D27D4EB4FL ^ kc * 0x165667B19E3779F9L;
        x ^= x >>> 32;
        x *= 0xD6E8FEB86659FD93L;
        return (int) (x ^ (x >>> 29));
    }

    private boolean insert(long ka, long kb, long kc) {
        int h = hash(ka, kb, kc) & mask;
        while (c[h] != 0) {
            if (c[h] == kc && a[h] == ka && b[h] == kb) return false;
            h = (h + 1) & mask;
        }
        a[h] = ka;
        b[h] = kb;
        c[h] = kc;
        size++;
        return true;
    }

    private void grow() {
        long[] oa = a, ob = b, oc = c;
        alloc(oa.length * 2);
        size = 0;
        for (int i = 0; i < oa.length; i++) if (oc[i] != 0) insert(oa[i], ob[i], oc[i]);
    }
}
