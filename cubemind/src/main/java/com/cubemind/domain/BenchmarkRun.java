package com.cubemind.domain;

import jakarta.persistence.*;

import java.time.Instant;

/** One solver attempt on one scramble, part of a benchmark batch. */
@Entity
@Table(name = "benchmark_run")
public class BenchmarkRun {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 36)
    private String batchId;

    @Column(nullable = false, length = 16)
    private String solver;

    private int scrambleDepth;

    @Column(nullable = false, length = 512)
    private String scramble;

    @Column(nullable = false, length = 16)
    private String status;

    private boolean solved;
    private int solutionLength;
    private long nodesExpanded;
    private long timeMs;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected BenchmarkRun() {}

    public BenchmarkRun(String batchId, String solver, int scrambleDepth, String scramble, String status,
                        boolean solved, int solutionLength, long nodesExpanded, long timeMs) {
        this.batchId = batchId;
        this.solver = solver;
        this.scrambleDepth = scrambleDepth;
        this.scramble = scramble;
        this.status = status;
        this.solved = solved;
        this.solutionLength = solutionLength;
        this.nodesExpanded = nodesExpanded;
        this.timeMs = timeMs;
    }

    public Long getId() { return id; }
    public String getBatchId() { return batchId; }
    public String getSolver() { return solver; }
    public int getScrambleDepth() { return scrambleDepth; }
    public String getScramble() { return scramble; }
    public String getStatus() { return status; }
    public boolean isSolved() { return solved; }
    public int getSolutionLength() { return solutionLength; }
    public long getNodesExpanded() { return nodesExpanded; }
    public long getTimeMs() { return timeMs; }
    public Instant getCreatedAt() { return createdAt; }
}
