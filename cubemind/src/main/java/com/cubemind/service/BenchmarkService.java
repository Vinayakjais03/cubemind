package com.cubemind.service;

import com.cubemind.domain.BenchmarkRun;
import com.cubemind.domain.BenchmarkRunRepository;
import com.cubemind.engine.Cube;
import com.cubemind.engine.Moves;
import com.cubemind.engine.Scrambler;
import com.cubemind.solver.SolveOptions;
import com.cubemind.solver.SolveResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class BenchmarkService {
    private final SolverRegistry solvers;
    private final BenchmarkRunRepository repo;

    public BenchmarkService(SolverRegistry solvers, BenchmarkRunRepository repo) {
        this.solvers = solvers;
        this.repo = repo;
    }

    /** Runs every requested solver on the same `count` random scrambles of length `depth`; every attempt is saved. */
    public List<BenchmarkRun> run(List<String> solverNames, int depth, int count, long timeoutMs, Long seed) {
        if (solverNames == null || solverNames.isEmpty()) throw new IllegalArgumentException("choose at least one solver");
        if (depth < 1 || depth > 14) throw new IllegalArgumentException("depth must be between 1 and 14");
        if (count < 1 || count > 25) throw new IllegalArgumentException("count must be between 1 and 25");
        if (timeoutMs < 100 || timeoutMs > 120_000) throw new IllegalArgumentException("timeoutMs must be between 100 and 120000");
        List<SolverType> types = solverNames.stream().map(SolverType::parse).distinct().toList();

        Random rnd = seed == null ? new Random() : new Random(seed);
        String batchId = UUID.randomUUID().toString();
        List<BenchmarkRun> rows = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int[] moves = Scrambler.random(depth, rnd);
            String scramble = Moves.format(moves);
            Cube start = Cube.solved().apply(moves);
            for (SolverType type : types) {
                SolveResult r = solvers.get(type).solve(start, new SolveOptions(depth, timeoutMs, 3_000_000));
                if (r.solved() && !start.apply(r.solution()).isSolved())
                    throw new IllegalStateException("Solver " + r.solver() + " returned an invalid solution");
                rows.add(new BenchmarkRun(batchId, r.solver(), depth, scramble, r.status(), r.solved(),
                        r.length(), r.nodesExpanded(), r.timeMs()));
            }
        }
        return repo.saveAll(rows);
    }

    public List<BenchmarkRun> recent() {
        return repo.findTop500ByOrderByIdDesc();
    }
}
