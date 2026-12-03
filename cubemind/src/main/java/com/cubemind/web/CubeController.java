package com.cubemind.web;

import com.cubemind.engine.Cube;
import com.cubemind.service.CubeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cube")
public class CubeController {
    public record ApplyRequest(String state, String moves) {}
    public record ScrambleRequest(Integer length, Long seed) {}
    public record CubeResponse(String state, boolean solved, String moves) {}

    private final CubeService cubes;

    public CubeController(CubeService cubes) {
        this.cubes = cubes;
    }

    @GetMapping("/solved")
    public CubeResponse solved() {
        return respond(Cube.solved(), "");
    }

    @PostMapping("/apply")
    public CubeResponse apply(@RequestBody ApplyRequest req) {
        return respond(cubes.apply(req.state(), req.moves()), req.moves());
    }

    @PostMapping("/scramble")
    public CubeResponse scramble(@RequestBody ScrambleRequest req) {
        String moves = cubes.randomScramble(req.length() == null ? 20 : req.length(), req.seed());
        return respond(Cube.solved().apply(moves), moves);
    }

    private static CubeResponse respond(Cube c, String moves) {
        return new CubeResponse(c.toFacelets(), c.isSolved(), moves == null ? "" : moves);
    }
}
