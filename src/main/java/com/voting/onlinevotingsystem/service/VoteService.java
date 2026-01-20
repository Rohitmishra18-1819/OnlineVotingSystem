package com.voting.onlinevotingsystem.service;
import com.voting.onlinevotingsystem.entity.Candidate;
import com.voting.onlinevotingsystem.entity.Vote;
import com.voting.onlinevotingsystem.entity.Voter;
import com.voting.onlinevotingsystem.repository.CandidateRepository;
import com.voting.onlinevotingsystem.repository.VoteRepository;
import com.voting.onlinevotingsystem.repository.VoterRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;
import java.util.List;
@Service
public class VoteService {

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private VoterRepository voterRepository;

    public Vote castVote(Long voterId, Long candidateId) {

        // Fetch voter
        Voter voter = voterRepository.findById(voterId)
                .orElseThrow(() -> new RuntimeException("Voter not found"));

        //  Check already voted
        if (voter.isVoted()) {
            throw new RuntimeException("Already voted");
        }

        // Fetch candidate
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new RuntimeException("Candidate not found"));

        // Increase vote count
        candidate.setTotalVotes(candidate.getTotalVotes() + 1);
        candidateRepository.save(candidate);

        //  Mark voter as voted
        voter.setVoted(true);
        voterRepository.save(voter);

        //  Save vote (IMPORTANT PART)
        Vote vote = new Vote();
        vote.setVoter(voter);
        vote.setCandidate(candidate);
        vote.setVoteTime(LocalDateTime.now());

        return voteRepository.save(vote);
    }

    public List<Vote> allVotes() {
        return voteRepository.findAll();
    }
}
