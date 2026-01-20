package com.voting.onlinevotingsystem.repository;

import com.voting.onlinevotingsystem.entity.Voter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoterRepository extends JpaRepository<Voter,Long> {
    Optional<Voter> findByEmail(String email);


    Optional<Voter> findByStudentId(String studentId);
}
