package com.cubemind;

import com.cubemind.engine.*;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CubeEngineTest {

    @Test
    void solvedCubeIsValid() {
        assertNull(Cubies.validate(Cube.solved().stickers()));
        assertTrue(Cube.solved().isSolved());
    }

    @Test
    void everyFaceTurnedFourTimesIsIdentity() {
        for (String f : new String[]{"U", "R", "F", "D", "L", "B"})
            assertTrue(Cube.solved().apply(f + " " + f + " " + f + " " + f).isSolved(), f);
    }

    @Test
    void moveFollowedByInverseIsIdentityAndDoubleIsTwoQuarters() {
        for (int m = 0; m < 18; m++) {
            assertTrue(Cube.solved().apply(new int[]{m}).apply(Moves.inverse(new int[]{m})).isSolved(), Moves.NAMES[m]);
            assertFalse(Cube.solved().apply(m).isSolved());
        }
        for (String f : new String[]{"U", "R", "F", "D", "L", "B"})
            assertEquals(Cube.solved().apply(f + " " + f), Cube.solved().apply(f + "2"));
    }

    @Test
    void clockwiseDirectionMatchesStandardNotation() {
        // R carries the F colour onto the right column of U; U carries the R colour onto the top row of F.
        byte[] afterR = Cube.solved().apply("R").stickers();
        assertEquals(2, afterR[2]);
        assertEquals(2, afterR[5]);
        assertEquals(2, afterR[8]);
        byte[] afterU = Cube.solved().apply("U").stickers();
        assertEquals(1, afterU[18]);
        assertEquals(1, afterU[19]);
        assertEquals(1, afterU[20]);
        // centres never move
        for (int m = 0; m < 18; m++)
            for (int f = 0; f < 6; f++) assertEquals(f, Cube.solved().apply(m).stickers()[f * 9 + 4]);
    }

    private static int order(String alg) {
        Cube c = Cube.solved();
        for (int k = 1; k <= 2000; k++) {
            c = c.apply(alg);
            if (c.isSolved()) return k;
        }
        return -1;
    }

    @Test
    void knownElementOrders() {
        assertEquals(6, order("R U R' U'"));
        assertEquals(105, order("R U"));
        assertEquals(2, order("R U R' U' R' F R2 U' R' U' R U R' F'")); // T-permutation
    }

    @Test
    void randomWalksStayLegalAndFaceletRoundTripWorks() {
        Random rnd = new Random(7);
        Cube c = Cube.solved();
        for (int i = 0; i < 2000; i++) {
            c = c.apply(rnd.nextInt(18));
            assertNull(Cubies.validate(c.stickers()));
            if (i % 100 == 0) assertEquals(c, Cube.fromFacelets(c.toFacelets()));
        }
    }

    @Test
    void validatorRejectsIllegalStates() {
        byte[] twisted = Cube.solved().stickers();           // twist one corner (UFR position)
        int[] corner = Cubies.CORNERS[0];
        byte t = twisted[corner[0]];
        twisted[corner[0]] = twisted[corner[1]];
        twisted[corner[1]] = twisted[corner[2]];
        twisted[corner[2]] = t;
        assertNotNull(Cubies.validate(twisted));

        byte[] flipped = Cube.solved().stickers();           // flip one edge
        int[] e = Cubies.EDGES[0];
        byte x = flipped[e[0]];
        flipped[e[0]] = flipped[e[1]];
        flipped[e[1]] = x;
        assertNotNull(Cubies.validate(flipped));

        byte[] swapped = Cube.solved().stickers();           // swap two edges (parity error)
        for (int k = 0; k < 2; k++) {
            byte y = swapped[Cubies.EDGES[0][k]];
            swapped[Cubies.EDGES[0][k]] = swapped[Cubies.EDGES[1][k]];
            swapped[Cubies.EDGES[1][k]] = y;
        }
        assertNotNull(Cubies.validate(swapped));

        assertThrows(IllegalArgumentException.class, () -> Cube.fromFacelets("short"));
        assertThrows(IllegalArgumentException.class, () -> Cube.fromFacelets("X".repeat(54)));
    }

    @Test
    void parserAcceptsNotationAndRejectsGarbage() {
        assertArrayEquals(new int[]{0, 4, 8}, Moves.parse("U R2 F'"));
        assertEquals("U R2 F'", Moves.format(Moves.parse("  U   R2 F' ")));
        assertEquals(0, Moves.parse("").length);
        assertThrows(IllegalArgumentException.class, () -> Moves.parse("X"));
        assertThrows(IllegalArgumentException.class, () -> Moves.parse("R3"));
        assertThrows(IllegalArgumentException.class, () -> Moves.parse("u"));
    }
}
