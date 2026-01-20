package com.voting.onlinevotingsystem.repository;

import com.voting.onlinevotingsystem.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateRepository extends JpaRepository<Candidate,Long> {
}
