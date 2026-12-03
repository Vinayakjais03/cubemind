package com.cubemind.solver;

import com.cubemind.engine.Cube;
import com.cubemind.engine.Moves;

import java.util.function.Supplier;

/**
 * IDA*: iterative deepening on f = g + h, where h is the exact corner-only distance from {@link CornerPdb}.
 * h never overestimates, so the first solution found is optimal in moves.
 */
public final class IdaStarSolver implements Solver {
    private static final int FOUND = -1;
    private static final int INF = Integer.MAX_VALUE;

    private final Supplier<CornerPdb> pdbSupplier;

    public IdaStarSolver(Supplier<CornerPdb> pdbSupplier) {
        this.pdbSupplier = pdbSupplier;
    }

    @Override
    public String name() {
        return "IDA_STAR";
    }

    private static final class Run {
        final CornerPdb pdb;
        final Budget budget;
        final byte[][] buf;
        final int[] path;
        int length;

        Run(CornerPdb pdb, Cube start, int maxDepth, Budget budget) {
            this.pdb = pdb;
            this.budget = budget;
            this.buf = new byte[maxDepth + 2][54];
            this.path = new int[maxDepth + 1];
            System.arraycopy(start.stickers(), 0, buf[0], 0, 54);
        }

        int search(int g, int pi, int oi, int last, int bound) {
            if (budget.tick()) return INF;
            int h = pdb.h(pi, oi);
            int f = g + h;
            if (f > bound) return f;
            if (h == 0 && Cube.isSolved(buf[g])) {
                length = g;
                return FOUND;
            }
            int min = INF;
            for (int m = 0; m < Moves.COUNT; m++) {
                if (!Moves.allowed(last, m)) continue;
                path[g] = m;
                Cube.applyMove(buf[g], buf[g + 1], m);
                int t = search(g + 1, CornerPdb.PERM_MOVE[pi * Moves.COUNT + m],
                        CornerPdb.ORI_MOVE[oi * Moves.COUNT + m], m, bound);
                if (t == FOUND) return FOUND;
                if (budget.stopped()) return INF;
                if (t < min) min = t;
            }
            return min;
        }
    }

    @Override
    public SolveResult solve(Cube start, SolveOptions o) {
        CornerPdb pdb = pdbSupplier.get(); // may build the table on first use; not counted in solve time
        long t0 = System.nanoTime();
        Budget budget = new Budget(o.timeoutMs());
        Run run = new Run(pdb, start, o.maxDepth(), budget);
        int[] k = CornerPdb.coords(start.stickers());
        int bound = pdb.h(k[0], k[1]);
        while (bound <= o.maxDepth()) {
            int t = run.search(0, k[0], k[1], -1, bound);
            if (t == FOUND) return SolveResult.found(name(), run.path, run.length, budget.nodes, t0);
            if (budget.stopped()) return SolveResult.stopped(name(), budget.stop, budget.nodes, t0);
            if (t == INF) break;
            bound = t;
        }
        return SolveResult.stopped(name(), "DEPTH_LIMIT", budget.nodes, t0);
    }
}
