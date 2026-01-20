package com.voting.onlinevotingsystem.controller;

import com.voting.onlinevotingsystem.entity.Admin;
import com.voting.onlinevotingsystem.entity.Voter;
import com.voting.onlinevotingsystem.service.AdminService;
import com.voting.onlinevotingsystem.service.OtpService;
import com.voting.onlinevotingsystem.service.VoterService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class HomeController {

    @Autowired
    private VoterService voterService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private OtpService otpService;

    // ---------------- HOME ----------------
    @GetMapping("/")
    public String index() {
        return "index";
    }

    // ---------------- LOGIN ----------------
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String loginDo(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam String role,
                          HttpSession session,
                          Model model) {

        // -------- ADMIN LOGIN --------
        if ("admin".equals(role)) {

            Optional<Admin> adminOpt = adminService.findByUsername(username);

            if (adminOpt.isPresent() &&
                    adminService.checkPassword(adminOpt.get(), password)) {

                session.setAttribute("admin", adminOpt.get());
                return "redirect:/admin/dashboard";
            }

            model.addAttribute("error", "Invalid admin credentials");
            return "login";
        }

        // -------- VOTER LOGIN --------
        Optional<Voter> voterOpt = voterService.findByEmail(username);

        if (voterOpt.isEmpty() ||
                !voterService.checkPassword(voterOpt.get(), password)) {

            model.addAttribute("error", "Invalid voter credentials");
            return "login";
        }

        Voter voter = voterOpt.get();

        if (!voter.isRegistered()) {
            model.addAttribute("error", "Not approved by admin.");
            return "login";
        }

        // OTP generate
        otpService.generateAndSendOtp(voter.getEmail());

        session.setAttribute("otpEmail", voter.getEmail());
        session.setAttribute("otpVoterId", voter.getId());

        return "otp";
    }

    // ---------------- OTP VERIFY (LOGIN) ----------------
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String otp,
                            HttpSession session,
                            Model model) {

        String email = (String) session.getAttribute("otpEmail");
        Long voterId = (Long) session.getAttribute("otpVoterId");

        if (email == null || voterId == null) {
            model.addAttribute("error", "Session expired. Login again.");
            return "login";
        }

        if (!otpService.verifyOtp(email, otp)) {
            model.addAttribute("error", "Invalid or expired OTP.");
            return "otp";
        }

        session.removeAttribute("otpEmail");
        session.removeAttribute("otpVoterId");

        session.setAttribute("voter",
                voterService.findById(voterId).orElse(null));

        return "redirect:/voter/dashboard";
    }

    // ---------------- REGISTER ----------------
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("voter", new Voter());
        return "register";
    }

    @PostMapping("/register")
    public String registerDo(@ModelAttribute Voter voter, Model model) {

        Optional<Voter> voterOpt =
                voterService.findByStudentId(voter.getStudentId());

        if (voterOpt.isEmpty()) {
            model.addAttribute("error", "Student ID not found. Contact admin.");
            model.addAttribute("voter", voter);
            return "register";
        }

        Voter existing = voterOpt.get();

        existing.setName(voter.getName());
        existing.setEmail(voter.getEmail());
        existing.setPhone(voter.getPhone());
        existing.setPassword(voter.getPassword());
        existing.setRegistered(true);

        voterService.save(existing);

        model.addAttribute("message",
                "Registration successful! Login now.");

        return "login";
    }

    // ---------------- FORGOT PASSWORD ----------------
    @GetMapping("/forgot-password")
    public String forgotForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotDo(@RequestParam String email,
                           HttpSession session,
                           Model model) {

        if (voterService.findByEmail(email).isEmpty()) {
            model.addAttribute("error", "Email not registered.");
            return "forgot-password";
        }

        otpService.generateAndSendOtp(email);
        session.setAttribute("forgotEmail", email);

        return "forgot-otp";
    }

    @PostMapping("/forgot-verify")
    public String forgotVerify(@RequestParam String otp,
                               @RequestParam String newPassword,
                               HttpSession session,
                               Model model) {

        String email = (String) session.getAttribute("forgotEmail");

        if (email == null) {
            model.addAttribute("error", "Session expired.");
            return "forgot-password";
        }

        if (!otpService.verifyOtp(email, otp)) {
            model.addAttribute("error", "Invalid or expired OTP.");
            return "forgot-otp";
        }

        Voter voter = voterService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        voter.setPassword(newPassword);
        voterService.save(voter);

        session.removeAttribute("forgotEmail");

        model.addAttribute("message",
                "Password updated successfully. Login now.");

        return "login";
    }
}
