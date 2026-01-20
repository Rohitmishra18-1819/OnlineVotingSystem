package com.voting.onlinevotingsystem.service;

import com.voting.onlinevotingsystem.entity.Admin;
import com.voting.onlinevotingsystem.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AdminService {
    @Autowired
    private AdminRepository adminRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public Optional<Admin> findByUsername(String username) {
        return adminRepository.findByUsername(username);
    }
    public boolean checkPassword(Admin admin, String rawPassword) {
        return encoder.matches(rawPassword, admin.getPassword());
    }
    public Admin save(Admin admin) {
        if (admin.getPassword() != null)
            admin.setPassword(encoder.encode(admin.getPassword()));
        return adminRepository.save(admin);
    }

}
