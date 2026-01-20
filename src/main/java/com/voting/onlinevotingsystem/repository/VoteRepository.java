package com.voting.onlinevotingsystem.repository;

import com.voting.onlinevotingsystem.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VoteRepository extends JpaRepository<Vote,Long> {
    List<Vote> findByCandidateId(Long candidateId);

    List<Vote> findByVoterId(long voterId);
}
