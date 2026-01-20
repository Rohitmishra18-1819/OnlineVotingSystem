package com.voting.onlinevotingsystem.controller;

import com.voting.onlinevotingsystem.entity.Candidate;
import com.voting.onlinevotingsystem.entity.Voter;
import com.voting.onlinevotingsystem.service.CandidateService;
import com.voting.onlinevotingsystem.service.VoterService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final VoterService voterService;
    private final CandidateService candidateService;

    public AdminController(VoterService voterService,
                           CandidateService candidateService) {
        this.voterService = voterService;
        this.candidateService = candidateService;
    }

    // ---------------- DASHBOARD ----------------
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null)
            return "redirect:/login";

        model.addAttribute("voters", voterService.listAll());
        model.addAttribute("candidates", candidateService.listAll());
        return "admin-dashboard";
    }

    // ---------------- ADD VOTER ----------------
    @PostMapping("/voter/add")
    public String addVoter(@RequestParam String studentId,
                           @RequestParam String name,
                           @RequestParam String email,
                           @RequestParam String phone) {

        Voter v = new Voter();
        v.setStudentId(studentId);
        v.setName(name);
        v.setEmail(email);
        v.setPhone(phone);

        // ✅ IMPORTANT FIX
        v.setPassword("TEMP@123");     // system-generated temp password
        v.setRegistered(false);
        v.setVoted(false);

        voterService.save(v);           // password auto-encoded inside service
        return "redirect:/admin/dashboard";
    }

    // ---------------- DELETE VOTER ----------------
    @PostMapping("/voter/delete")
    public String deleteVoter(@RequestParam Long id) {
        voterService.deleteById(id);    // ✅ actual delete
        return "redirect:/admin/dashboard";
    }

    // ---------------- ADD CANDIDATE ----------------
    @PostMapping("/candidate/add")
    public String addCandidate(@RequestParam String name,
                               @RequestParam String party) {

        Candidate c = new Candidate();
        c.setCandidateName(name);
        c.setParty(party);
        c.setTotalVotes(0);

        candidateService.save(c);
        return "redirect:/admin/dashboard";
    }

    // ---------------- DELETE CANDIDATE ----------------
    @PostMapping("/candidate/delete")
    public String deleteCandidate(@RequestParam Long id) {
        candidateService.deleteById(id);
        return "redirect:/admin/dashboard";
    }
}
