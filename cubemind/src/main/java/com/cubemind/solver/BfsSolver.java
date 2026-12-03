package com.cubemind.solver;

import com.cubemind.engine.Cube;
import com.cubemind.engine.Moves;

import java.util.ArrayList;
import java.util.List;

/** Breadth-first search with a visited set. Optimal (fewest moves), but memory grows ~13x per level. */
public final class BfsSolver implements Solver {
    private static final class Node {
        byte[] state;
        final Node parent;
        final int move;

        Node(byte[] state, Node parent, int move) {
            this.state = state;
            this.parent = parent;
            this.move = move;
        }
    }

    @Override
    public String name() {
        return "BFS";
    }

    @Override
    public SolveResult solve(Cube start, SolveOptions o) {
        long t0 = System.nanoTime();
        Budget budget = new Budget(o.timeoutMs());
        byte[] s0 = start.stickers();
        if (Cube.isSolved(s0)) return SolveResult.found(name(), new int[0], 0, 0, t0);

        StateSet seen = new StateSet();
        seen.add(s0);
        List<Node> frontier = new ArrayList<>();
        frontier.add(new Node(s0, null, -1));

        for (int depth = 0; depth < o.maxDepth(); depth++) {
            List<Node> next = new ArrayList<>();
            for (Node n : frontier) {
                if (budget.tick()) return SolveResult.stopped(name(), budget.stop, budget.nodes, t0);
                int last = n.move;
                for (int m = 0; m < Moves.COUNT; m++) {
                    if (!Moves.allowed(last, m)) continue;
                    byte[] child = new byte[54];
                    Cube.applyMove(n.state, child, m);
                    if (!seen.add(child)) continue;
                    Node cn = new Node(child, n, m);
                    if (Cube.isSolved(child)) return found(cn, depth + 1, budget.nodes, t0);
                    next.add(cn);
                }
                n.state = null; // expanded: free memory, only parent links are needed
                if (seen.size() > o.maxBfsStates())
                    return SolveResult.stopped(name(), "STATE_LIMIT", budget.nodes, t0);
            }
            frontier = next;
        }
        return SolveResult.stopped(name(), "DEPTH_LIMIT", budget.nodes, t0);
    }

    private SolveResult found(Node goal, int len, long nodes, long t0) {
        int[] path = new int[len];
        Node n = goal;
        for (int i = len - 1; i >= 0; i--) {
            path[i] = n.move;
            n = n.parent;
        }
        return SolveResult.found(name(), path, len, nodes, t0);
    }
}
