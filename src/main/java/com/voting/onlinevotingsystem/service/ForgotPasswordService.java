package com.voting.onlinevotingsystem.service;

import com.voting.onlinevotingsystem.entity.Otp;
import com.voting.onlinevotingsystem.entity.Voter;
import com.voting.onlinevotingsystem.repository.OtpRepository;
import com.voting.onlinevotingsystem.repository.VoterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ForgotPasswordService {

    @Autowired
    private VoterRepository voterRepository;

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private BCryptPasswordEncoder encoder;

    // 1️⃣ Send OTP
    public void sendOtp(String email) {

        // check email exists
        Voter voter = voterRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not registered"));

        // delete old OTP
        otpRepository.deleteByEmail(email);

        // generate OTP
        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);

        Otp otpEntity = new Otp();
        otpEntity.setEmail(email);
        otpEntity.setOtp(otp);
        otpEntity.setExpiry(LocalDateTime.now().plusMinutes(5));

        otpRepository.save(otpEntity);

        // TODO: Send email (for now console)
        System.out.println("OTP for " + email + " : " + otp);
    }

    // 2️⃣ Verify OTP & Reset Password
    public void resetPassword(String email, String otp, String newPassword) {

        Otp otpEntity = otpRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("OTP not found"));

        if (otpEntity.getExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }

        if (!otpEntity.getOtp().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        Voter voter = voterRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        voter.setPassword(encoder.encode(newPassword));
        voterRepository.save(voter);

        otpRepository.deleteByEmail(email);
    }
}
