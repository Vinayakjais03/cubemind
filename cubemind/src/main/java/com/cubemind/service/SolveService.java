package com.cubemind.service;

import com.cubemind.domain.SolveSession;
import com.cubemind.domain.SolveSessionRepository;
import com.cubemind.engine.Cube;
import com.cubemind.solver.SolveOptions;
import com.cubemind.solver.SolveResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SolveService {
    private final CubeService cubes;
    private final SolverRegistry solvers;
    private final SolveSessionRepository repo;

    public SolveService(CubeService cubes, SolverRegistry solvers, SolveSessionRepository repo) {
        this.cubes = cubes;
        this.solvers = solvers;
        this.repo = repo;
    }

    public SolveSession solve(String state, String scramble, String solverName, Integer maxDepth, Long timeoutMs) {
        Cube start = cubes.parse(state);
        SolverType type = SolverType.parse(solverName);
        int depth = maxDepth == null ? 20 : maxDepth;
        long timeout = timeoutMs == null ? 30_000 : timeoutMs;
        if (timeout > 300_000) throw new IllegalArgumentException("timeoutMs must be at most 300000");
        SolveResult r = solvers.get(type).solve(start, new SolveOptions(depth, timeout, 3_000_000));
        if (r.solved() && !start.apply(r.solution()).isSolved())
            throw new IllegalStateException("Solver " + r.solver() + " returned a solution that does not solve the cube");
        String sc = scramble == null || scramble.isBlank() ? null : trim(scramble.trim(), 2048);
        return repo.save(new SolveSession(start.toFacelets(), sc, r.solver(), r.status(), r.solved(),
                r.solution(), r.length(), r.nodesExpanded(), r.timeMs()));
    }

    public List<SolveSession> recent() {
        return repo.findTop50ByOrderByIdDesc();
    }

    private static String trim(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }
}
