package com.voting.onlinevotingsystem.service;
import com.voting.onlinevotingsystem.entity.Voter;
import com.voting.onlinevotingsystem.repository.VoterRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.List;
import java.util.Optional;

@Service
public class VoterService {

    @Autowired
    private VoterRepository voterRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public Voter save(Voter v) {
        if (v.getPassword() != null && !v.getPassword().startsWith("$2a$")) {
            v.setPassword(encoder.encode(v.getPassword()));
        }
        return voterRepository.save(v);
    }

    public Optional<Voter> findByEmail(String email) {

        return voterRepository.findByEmail(email);
    }

    public Optional<Voter> findById(Long id)
    {
        return voterRepository.findById(id);
    }

    public Optional<Voter> findByStudentId(String studentId)
    {
        return voterRepository.findByStudentId(studentId);
    }

    public List<Voter> listAll() {

        return voterRepository.findAll();
    }

    public Voter validateVoter(String email, String rawPassword) {
        Optional<Voter> optionalVoter = voterRepository.findByEmail(email);
        if (optionalVoter.isPresent() && checkPassword(optionalVoter.get(), rawPassword)) {
            return optionalVoter.get();
        }
        return null;
    }

    public boolean checkPassword(Voter voter, String rawPassword) {
        return encoder.matches(rawPassword, voter.getPassword());
    }

    public void deleteById(Long id) {
        voterRepository.deleteById(id);
    }
}

