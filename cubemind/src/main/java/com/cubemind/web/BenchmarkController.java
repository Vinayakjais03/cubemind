package com.cubemind.web;

import com.cubemind.domain.BenchmarkRun;
import com.cubemind.service.BenchmarkService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/benchmarks")
public class BenchmarkController {
    public record BenchmarkRequest(List<String> solvers, Integer depth, Integer count, Long timeoutMs, Long seed) {}

    private final BenchmarkService benchmarks;

    public BenchmarkController(BenchmarkService benchmarks) {
        this.benchmarks = benchmarks;
    }

    @PostMapping
    public List<BenchmarkRun> run(@RequestBody BenchmarkRequest req) {
        return benchmarks.run(req.solvers(),
                req.depth() == null ? 5 : req.depth(),
                req.count() == null ? 5 : req.count(),
                req.timeoutMs() == null ? 10_000 : req.timeoutMs(),
                req.seed());
    }

    @GetMapping
    public List<BenchmarkRun> recent() {
        return benchmarks.recent();
    }
}
