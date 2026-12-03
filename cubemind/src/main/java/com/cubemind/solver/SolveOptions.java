package com.cubemind.solver;

/**
 * @param maxDepth     longest solution (in moves) the solver may return / search for
 * @param timeoutMs    wall-clock limit for the search
 * @param maxBfsStates cap on distinct states BFS may store (memory guard, BFS only)
 */
public record SolveOptions(int maxDepth, long timeoutMs, int maxBfsStates) {
    public SolveOptions {
        if (maxDepth < 0 || maxDepth > 30) throw new IllegalArgumentException("maxDepth must be between 0 and 30");
        if (timeoutMs <= 0) throw new IllegalArgumentException("timeoutMs must be positive");
        if (maxBfsStates <= 0) throw new IllegalArgumentException("maxBfsStates must be positive");
    }

    public static SolveOptions defaults() {
        return new SolveOptions(20, 30_000, 3_000_000);
    }
}
