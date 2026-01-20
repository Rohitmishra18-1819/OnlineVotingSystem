package com.voting.onlinevotingsystem.service;

import com.voting.onlinevotingsystem.entity.Candidate;
import com.voting.onlinevotingsystem.repository.CandidateRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;

    //  Constructor Injection (recommended)
    public CandidateService(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    // Save / Update candidate
    public Candidate save(Candidate candidate) {
        return candidateRepository.save(candidate);
    }

    // Get all candidates
    public List<Candidate> listAll() {
        return candidateRepository.findAll();
    }

    // Get candidate by id
    public Optional<Candidate> findById(Long id) {
        return candidateRepository.findById(id);
    }

    // Delete candidate by id
    public void deleteById(Long id) {
        candidateRepository.deleteById(id);
    }
}
