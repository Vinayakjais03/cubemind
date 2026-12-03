package com.cubemind.service;

public enum SolverType {
    BFS, DFS, IDDFS, IDA_STAR;

    public static SolverType parse(String s) {
        if (s == null) throw new IllegalArgumentException("solver is required (BFS, DFS, IDDFS, IDA_STAR)");
        try {
            return valueOf(s.trim().toUpperCase().replace("*", "_STAR").replace('-', '_'));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown solver '" + s + "'. Use BFS, DFS, IDDFS or IDA_STAR");
        }
    }
}
