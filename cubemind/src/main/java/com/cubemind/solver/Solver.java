package com.cubemind.solver;

import com.cubemind.engine.Cube;

public interface Solver {
    String name();

    SolveResult solve(Cube start, SolveOptions options);
}
