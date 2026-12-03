package com.cubemind.solver;

/** Node counter with a wall-clock deadline, polled every 4096 nodes. */
final class Budget {
    private final long deadline;
    long nodes;
    String stop;

    Budget(long timeoutMs) {
        this.deadline = System.nanoTime() + timeoutMs * 1_000_000L;
    }

    /** Counts one node; returns true when the search must stop. */
    boolean tick() {
        nodes++;
        if ((nodes & 0xFFF) == 0 && System.nanoTime() > deadline) stop = "TIMEOUT";
        return stop != null;
    }

    boolean stopped() {
        return stop != null;
    }
}
