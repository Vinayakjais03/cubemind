package com.cubemind.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "solve_session")
public class SolveSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 54)
    private String startState;

    @Column(length = 2048)
    private String scramble;

    @Column(nullable = false, length = 16)
    private String solver;

    @Column(nullable = false, length = 16)
    private String status;

    private boolean solved;

    @Column(length = 1024)
    private String solution;

    private int solutionLength;
    private long nodesExpanded;
    private long timeMs;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected SolveSession() {}

    public SolveSession(String startState, String scramble, String solver, String status, boolean solved,
                        String solution, int solutionLength, long nodesExpanded, long timeMs) {
        this.startState = startState;
        this.scramble = scramble;
        this.solver = solver;
        this.status = status;
        this.solved = solved;
        this.solution = solution;
        this.solutionLength = solutionLength;
        this.nodesExpanded = nodesExpanded;
        this.timeMs = timeMs;
    }

    public Long getId() { return id; }
    public String getStartState() { return startState; }
    public String getScramble() { return scramble; }
    public String getSolver() { return solver; }
    public String getStatus() { return status; }
    public boolean isSolved() { return solved; }
    public String getSolution() { return solution; }
    public int getSolutionLength() { return solutionLength; }
    public long getNodesExpanded() { return nodesExpanded; }
    public long getTimeMs() { return timeMs; }
    public Instant getCreatedAt() { return createdAt; }
}
