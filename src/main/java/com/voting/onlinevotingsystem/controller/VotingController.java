package com.voting.onlinevotingsystem.controller;
import com.voting.onlinevotingsystem.service.CandidateService;
import com.voting.onlinevotingsystem.service.VoteService;
import com.voting.onlinevotingsystem.entity.Voter;
import com.voting.onlinevotingsystem.entity.Candidate;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.util.List;

@Controller
@RequestMapping("/vote")
public class VotingController {

    private final CandidateService candidateService;
    private final VoteService voteService;

    // Voting center coordinates (Department of Computer Applications, CUSAT)
    private static final double CENTER_LAT = 10.044815;
    private static final double CENTER_LON = 76.327541;
    private static final double MAX_DISTANCE_METERS = 1000.0; // 1 km radius

    public VotingController(CandidateService candidateService, VoteService voteService) {
        this.candidateService = candidateService;
        this.voteService = voteService;
    }

    // Show voting page
    @GetMapping("/cast")
    public String castForm(HttpSession session, Model model) {
        Voter voter = (Voter) session.getAttribute("voter");
        if (voter == null) return "redirect:/login";

        List<Candidate> candidates = candidateService.listAll();
        model.addAttribute("candidates", candidates);
        model.addAttribute("voter", voter);
        return "cast";
    }

    // Handle vote submission
    @PostMapping("/cast")
    public String castVote(
            @RequestParam Long candidateId,
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            HttpSession session,
            Model model) {

        Voter voter = (Voter) session.getAttribute("voter");
        if (voter == null) return "redirect:/login";

        // Check if already voted
        if (voter.isVoted()) {
            model.addAttribute("message", "⚠️ You have already cast your vote!");
            return castForm(session, model);
        }

        //  Distance-based check (Haversine formula)
        double distance = haversineDistance(latitude, longitude, CENTER_LAT, CENTER_LON);

        if (distance > MAX_DISTANCE_METERS) {
            model.addAttribute("message",
                    String.format(" You are %.2f meters away. Voting allowed only within 1 km!", distance));
            return castForm(session, model);
        }

        //  Cast vote
        try {
            voteService.castVote(voter.getId(), candidateId);
            voter.setVoted(true);
            session.setAttribute("voter", voter);
            model.addAttribute("message", " Vote cast successfully!");
        } catch (RuntimeException e) {
            model.addAttribute("message", e.getMessage());
        }

        return castForm(session, model);
    }

    // Utility method: calculate distance between two GPS points (in meters)
    private double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000; // Earth radius in meters
        double latRad1 = Math.toRadians(lat1);
        double latRad2 = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(latRad1) * Math.cos(latRad2)
                * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}

