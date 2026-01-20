package com.voting.onlinevotingsystem;

import com.voting.onlinevotingsystem.entity.Admin;
import com.voting.onlinevotingsystem.repository.AdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class OnlineVotingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineVotingSystemApplication.class, args);
    }

    // create default admin if not exists
    @Bean
    CommandLineRunner createDefaultAdmin(AdminRepository adminRepository) {
        return args -> {
            if (adminRepository.count() == 0) {
                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                Admin admin = new Admin();
                admin.setUsername("admin123@gmail.com");
                admin.setPassword(encoder.encode("Sona1819"));
                adminRepository.save(admin);

                System.out.println(
                        "Default admin created -> username: admin, password: Sona1819"
                );
            }
        };
    }
}
