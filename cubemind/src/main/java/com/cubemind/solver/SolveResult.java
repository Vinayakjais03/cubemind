package com.cubemind.solver;

import com.cubemind.engine.Moves;

/** status: SOLVED, TIMEOUT, DEPTH_LIMIT (searched everything up to maxDepth, no solution) or STATE_LIMIT (BFS memory cap). */
public record SolveResult(String solver, boolean solved, String status, String solution, int length,
                          long nodesExpanded, long timeMs) {

    static SolveResult found(String solver, int[] moves, int len, long nodes, long startNanos) {
        return new SolveResult(solver, true, "SOLVED", Moves.format(moves, len), len, nodes, ms(startNanos));
    }

    static SolveResult stopped(String solver, String status, long nodes, long startNanos) {
        return new SolveResult(solver, false, status, "", 0, nodes, ms(startNanos));
    }

    private static long ms(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
