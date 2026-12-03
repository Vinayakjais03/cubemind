package com.cubemind.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SolveSessionRepository extends JpaRepository<SolveSession, Long> {
    List<SolveSession> findTop50ByOrderByIdDesc();
}
