package com.voting.onlinevotingsystem.controller;
import com.voting.onlinevotingsystem.entity.Voter;
import com.voting.onlinevotingsystem.entity.Candidate;
import com.voting.onlinevotingsystem.service.VoterService;
import com.voting.onlinevotingsystem.service.CandidateService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpSession;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/voter")
public class VoterController {

    private final VoterService voterService;
    private final CandidateService candidateService;

    // Constructor injection
    public VoterController(VoterService voterService, CandidateService candidateService) {
        this.voterService = voterService;
        this.candidateService = candidateService;
    }

    // Login page
    @GetMapping("/login")
    public String loginPage() {
        return "login"; // login.html
    }

    // Login process
    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        Voter voter = voterService.validateVoter(email, password);

        if (voter != null) {
            session.setAttribute("voter", voter);
            return "redirect:/voter/dashboard";
        } else {
            model.addAttribute("error", "Invalid email or password!");
            return "login";
        }
    }


    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Voter v = (Voter) session.getAttribute("voter");

        if (v == null) {
            return "redirect:/voter/login";
        }

        model.addAttribute("voter", v);


        List<Candidate> candidates = candidateService.listAll();
        model.addAttribute("candidates", candidates);


        LocalTime votingEnd = LocalTime.of(19, 0);
        boolean votingActive = LocalTime.now().isBefore(votingEnd);
        model.addAttribute("votingActive", votingActive);

        return "voter-dashboard";
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/voter/login";
    }
}
