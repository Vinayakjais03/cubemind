package com.cubemind.service;

import com.cubemind.solver.*;
import org.springframework.stereotype.Component;

@Component
public class SolverRegistry {
    private final Solver bfs = new BfsSolver();
    private final Solver dfs = new DfsSolver();
    private final Solver iddfs = new IddfsSolver();
    private final Solver idaStar;

    public SolverRegistry(PdbProvider pdb) {
        this.idaStar = new IdaStarSolver(pdb::get);
    }

    public Solver get(SolverType type) {
        return switch (type) {
            case BFS -> bfs;
            case DFS -> dfs;
            case IDDFS -> iddfs;
            case IDA_STAR -> idaStar;
        };
    }
}
