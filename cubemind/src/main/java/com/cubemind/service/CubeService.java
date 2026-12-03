package com.cubemind.service;

import com.cubemind.engine.Cube;
import com.cubemind.engine.Moves;
import com.cubemind.engine.Scrambler;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class CubeService {
    public Cube parse(String state) {
        return state == null || state.isBlank() ? Cube.solved() : Cube.fromFacelets(state.trim());
    }

    public Cube apply(String state, String moves) {
        return parse(state).apply(moves);
    }

    /** Returns the scramble as notation; the scrambled cube is Cube.solved().apply(notation). */
    public String randomScramble(int length, Long seed) {
        if (length < 1 || length > 100) throw new IllegalArgumentException("length must be between 1 and 100");
        Random rnd = seed == null ? new Random() : new Random(seed);
        return Moves.format(Scrambler.random(length, rnd));
    }
}
