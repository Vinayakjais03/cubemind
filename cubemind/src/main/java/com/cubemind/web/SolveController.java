package com.cubemind.web;

import com.cubemind.domain.SolveSession;
import com.cubemind.service.PdbProvider;
import com.cubemind.service.SolveService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SolveController {
    public record SolveRequest(String state, String scramble, String solver, Integer maxDepth, Long timeoutMs) {}

    private final SolveService solves;
    private final PdbProvider pdb;

    public SolveController(SolveService solves, PdbProvider pdb) {
        this.solves = solves;
        this.pdb = pdb;
    }

    @PostMapping("/solve")
    public SolveSession solve(@RequestBody SolveRequest req) {
        return solves.solve(req.state(), req.scramble(), req.solver(), req.maxDepth(), req.timeoutMs());
    }

    @GetMapping("/sessions")
    public List<SolveSession> sessions() {
        return solves.recent();
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of("pdbReady", pdb.isReady());
    }
}
