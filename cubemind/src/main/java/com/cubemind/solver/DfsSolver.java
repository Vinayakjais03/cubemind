package com.cubemind.solver;

import com.cubemind.engine.Cube;
import com.cubemind.engine.Moves;

/**
 * Plain depth-first search bounded by maxDepth. Returns the first solution it meets, which is
 * NOT guaranteed to be the shortest. No heuristic: expect it to be the weakest solver.
 */
public final class DfsSolver implements Solver {
    @Override
    public String name() {
        return "DFS";
    }

    private static final class Run {
        final byte[][] buf;
        final int[] path;
        final Budget budget;
        final int limit;
        int length = -1;

        Run(Cube start, int limit, Budget budget) {
            this.limit = limit;
            this.budget = budget;
            this.buf = new byte[limit + 2][54];
            this.path = new int[limit + 1];
            System.arraycopy(start.stickers(), 0, buf[0], 0, 54);
        }

        boolean dfs(int g, int last) {
            if (budget.tick()) return false;
            if (Cube.isSolved(buf[g])) {
                length = g;
                return true;
            }
            if (g == limit) return false;
            for (int m = 0; m < Moves.COUNT; m++) {
                if (!Moves.allowed(last, m)) continue;
                path[g] = m;
                Cube.applyMove(buf[g], buf[g + 1], m);
                if (dfs(g + 1, m)) return true;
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
        if (run.dfs(0, -1)) return SolveResult.found(name(), run.path, run.length, budget.nodes, t0);
        return SolveResult.stopped(name(), budget.stopped() ? budget.stop : "DEPTH_LIMIT", budget.nodes, t0);
    }
}
