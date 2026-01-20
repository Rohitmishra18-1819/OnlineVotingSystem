package com.voting.onlinevotingsystem.service;


import com.voting.onlinevotingsystem.entity.Otp;
import com.voting.onlinevotingsystem.repository.OtpRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class OtpService {
    @Autowired
    private OtpRepository otpRepository;
    @Autowired
    private EmailService emailService;
    private final Random random = new Random();

    public String generateAndSendOtp(String email){
        String otpCode = String.format("%04d", random.nextInt(10000));
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);

        Otp otp = otpRepository.findByEmail(email).orElse(new Otp());
        otp.setEmail(email);
        otp.setOtp(otpCode);
        otp.setExpiry(expiry);
        otpRepository.save(otp);

        emailService.sendOtp(email, otpCode);
        return otpCode;
    }

    public boolean verifyOtp(String email, String code){
        Optional<Otp> maybe = otpRepository.findByEmail(email);
        if(maybe.isEmpty()) return false;
        Otp otp = maybe.get();
        if(otp.getExpiry().isBefore(LocalDateTime.now())) return false;
        return otp.getOtp().equals(code);
    }
}
