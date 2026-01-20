package com.voting.onlinevotingsystem.controller;
import com.voting.onlinevotingsystem.service.CandidateService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.beans.factory.annotation.Value;
import com.voting.onlinevotingsystem.entity.Admin;
import com.voting.onlinevotingsystem.entity.Candidate;


import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

@Controller
public class ResultController {

    private final CandidateService candidateService;

    @Value("${app.voting.end}")
    private String endTimeStr;   // "14:00" type

    public ResultController(CandidateService candidateService){
        this.candidateService = candidateService;
    }

    // Method to convert string "HH:mm" to LocalTime
    private LocalTime getEndTime() {
        String[] parts = endTimeStr.split(":");
        return LocalTime.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }

    @GetMapping("/result")
    public String resultPage(Model model){
        LocalTime now = LocalTime.now();

        if(now.isBefore(getEndTime())) {
            model.addAttribute("message", "Results will be available after voting ends at " + endTimeStr);
            return "result";
        }

        List<Candidate> list = candidateService.listAll();

        if(list.isEmpty()){
            model.addAttribute("message", "No candidates found or no votes cast yet.");
            return "result";
        }

        Candidate winner = list.stream()
                .max(Comparator.comparingInt(Candidate::getTotalVotes))
                .orElse(null);

        model.addAttribute("candidates", list);
        model.addAttribute("winner", winner);
        return "result";
    }
}

