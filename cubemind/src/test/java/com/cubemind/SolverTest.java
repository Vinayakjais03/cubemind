package com.cubemind;

import com.cubemind.engine.Cube;
import com.cubemind.engine.Moves;
import com.cubemind.engine.Scrambler;
import com.cubemind.solver.*;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SolverTest {
    private static CornerPdb pdb;

    private static synchronized CornerPdb pdb() {
        if (pdb == null) pdb = CornerPdb.loadOrBuild(Path.of("data", "corner-pdb.bin"));
        return pdb;
    }

    private static final Solver BFS = new BfsSolver();
    private static final Solver DFS = new DfsSolver();
    private static final Solver IDDFS = new IddfsSolver();
    private static final Solver IDA = new IdaStarSolver(SolverTest::pdb);

    private static Cube scramble(long seed, int depth) {
        return Cube.solved().apply(Scrambler.random(depth, new Random(seed)));
    }

    private static void assertValidSolution(Cube start, SolveResult r) {
        assertTrue(r.solved(), r.solver() + " failed: " + r.status());
        assertEquals(r.length(), Moves.parse(r.solution()).length);
        assertTrue(start.apply(r.solution()).isSolved(), r.solver() + " solution does not solve the cube");
    }

    @Test
    void cornerTableMatchesKnownDistanceDistribution() {
        long[] expected = {1, 18, 243, 2874, 28000, 205416, 1168516, 5402628, 20776176, 45391616, 15139616, 64736};
        long[] d = pdb().distribution();
        for (int i = 0; i < expected.length; i++) assertEquals(expected[i], d[i], "distance " + i);
        assertEquals(0L, d[12] + d[13] + d[14]);
        assertEquals(0L, d[15]); // every state reached
    }

    @Test
    void cornerDistanceIsAdmissibleAndExactOnShortScrambles() {
        for (int depth = 1; depth <= 3; depth++)
            for (long seed = 0; seed < 5; seed++) {
                Cube c = scramble(seed * 31 + depth, depth);
                assertTrue(pdb().cornerDistance(c) <= depth);
            }
        assertEquals(0, pdb().cornerDistance(Cube.solved()));
        assertEquals(1, pdb().cornerDistance(Cube.solved().apply("R")));
    }

    @Test
    void alreadySolvedCubeNeedsZeroMoves() {
        for (Solver s : new Solver[]{BFS, DFS, IDDFS, IDA}) {
            SolveResult r = s.solve(Cube.solved(), SolveOptions.defaults());
            assertTrue(r.solved());
            assertEquals(0, r.length());
        }
    }

    @Test
    void singleMoveIsSolvedInOneMoveByEverySolver() {
        for (int m = 0; m < 18; m++) {
            Cube c = Cube.solved().apply(m);
            for (Solver s : new Solver[]{BFS, DFS, IDDFS, IDA}) {
                SolveResult r = s.solve(c, new SolveOptions(3, 10_000, 3_000_000));
                assertValidSolution(c, r);
                if (s != DFS) assertEquals(1, r.length());
            }
        }
    }

    @Test
    void optimalSolversAgreeAndSolutionsAreCorrect() {
        for (int depth = 2; depth <= 5; depth++)
            for (long seed = 1; seed <= 4; seed++) {
                Cube c = scramble(seed * 1000 + depth, depth);
                SolveOptions o = new SolveOptions(depth, 60_000, 3_000_000);
                SolveResult bfs = BFS.solve(c, o), iddfs = IDDFS.solve(c, o), ida = IDA.solve(c, o), dfs = DFS.solve(c, o);
                assertValidSolution(c, bfs);
                assertValidSolution(c, iddfs);
                assertValidSolution(c, ida);
                assertValidSolution(c, dfs);
                assertTrue(bfs.length() <= depth);
                assertEquals(bfs.length(), iddfs.length());
                assertEquals(bfs.length(), ida.length()); // equal => heuristic never overestimated here
                assertTrue(dfs.length() >= bfs.length());
            }
    }

    @Test
    void idaStarSolvesDeeperScramblesOptimallyBoundedByScrambleLength() {
        for (int depth = 8; depth <= 10; depth++) {
            Cube c = scramble(depth * 77L, depth);
            SolveResult r = IDA.solve(c, new SolveOptions(depth, 120_000, 3_000_000));
            assertValidSolution(c, r);
            assertTrue(r.length() <= depth);
            System.out.println("IDA* depth " + depth + ": len=" + r.length() + " nodes=" + r.nodesExpanded() + " ms=" + r.timeMs());
        }
    }

    @Test
    void iddfsMatchesIdaStarOnDepth7() {
        Cube c = scramble(4242, 7);
        SolveOptions o = new SolveOptions(7, 120_000, 3_000_000);
        SolveResult a = IDDFS.solve(c, o), b = IDA.solve(c, o);
        assertValidSolution(c, a);
        assertValidSolution(c, b);
        assertEquals(a.length(), b.length());
        assertTrue(b.nodesExpanded() < a.nodesExpanded(), "heuristic should prune: " + b.nodesExpanded() + " vs " + a.nodesExpanded());
    }

    @Test
    void limitsAreReportedHonestly() {
        Cube hard = scramble(99, 12);
        SolveResult t = IDDFS.solve(hard, new SolveOptions(12, 300, 3_000_000));
        assertFalse(t.solved());
        assertEquals("TIMEOUT", t.status());

        Cube c = scramble(5, 5);
        SolveResult d = IDDFS.solve(Cube.solved().apply("R U F"), new SolveOptions(2, 10_000, 3_000_000));
        assertFalse(d.solved());
        assertEquals("DEPTH_LIMIT", d.status());

        SolveResult s = BFS.solve(c, new SolveOptions(5, 60_000, 1000));
        assertEquals("STATE_LIMIT", s.status());
    }
}
