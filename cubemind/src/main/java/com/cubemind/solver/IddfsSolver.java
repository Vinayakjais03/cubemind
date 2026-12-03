package com.cubemind.solver;

import com.cubemind.engine.Cube;
import com.cubemind.engine.Moves;

/** Iterative-deepening DFS: repeated depth-limited DFS with limit 0,1,2,... Optimal, low memory, no heuristic. */
public final class IddfsSolver implements Solver {
    @Override
    public String name() {
        return "IDDFS";
    }

    private static final class Run {
        final byte[][] buf;
        final int[] path;
        final Budget budget;
        int limit;

        Run(Cube start, int maxDepth, Budget budget) {
            this.budget = budget;
            this.buf = new byte[maxDepth + 2][54];
            this.path = new int[maxDepth + 1];
            System.arraycopy(start.stickers(), 0, buf[0], 0, 54);
        }

        /** Solution of exactly `limit` moves; shallower ones were ruled out by earlier iterations. */
        boolean dls(int g, int last) {
            if (budget.tick()) return false;
            if (g == limit) return Cube.isSolved(buf[g]);
            for (int m = 0; m < Moves.COUNT; m++) {
                if (!Moves.allowed(last, m)) continue;
                path[g] = m;
                Cube.applyMove(buf[g], buf[g + 1], m);
                if (dls(g + 1, m)) return true;
                if (budget.stopped()) return false;
            }
            return false;
        }
    }

    @Override
    public SolveResult solve(Cube start, SolveOptions o) {
        long t0 = System.nanoTime();
        Budget budget = new Budget(o.timeoutMs());
        Run run = new Run(start, o.maxDepth(), budget);
        for (int limit = 0; limit <= o.maxDepth(); limit++) {
            run.limit = limit;
            if (run.dls(0, -1)) return SolveResult.found(name(), run.path, limit, budget.nodes, t0);
            if (budget.stopped()) return SolveResult.stopped(name(), budget.stop, budget.nodes, t0);
        }
        return SolveResult.stopped(name(), "DEPTH_LIMIT", budget.nodes, t0);
    }
}
