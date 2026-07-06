package com.anurag.campussync;
 
import com.anurag.campussync.entity.User;
import com.anurag.campussync.enums.Role;
import com.anurag.campussync.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;
 
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class CampusSyncApplication {
 
    public static void main(String[] args) {
        SpringApplication.run(CampusSyncApplication.class, args);
    }
 
    @Bean
    CommandLineRunner dataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByEmail("admin@anurag.edu.in")) {
                User admin = User.builder()
                    .name("Super Admin")
                    .email("admin@anurag.edu.in")
                    .passwordHash(passwordEncoder.encode("Admin@123"))
                    .role(Role.SUPER_ADMIN)
                    .isApproved(true)
                    .isActive(true)
                    .build();
                userRepository.save(admin);
                System.out.println("==============================================");
                System.out.println("  CampusSync started - Anurag University");
                System.out.println("  Default Admin: admin@anurag.edu.in");
                System.out.println("  Default Password: Admin@123");
                System.out.println("  CHANGE THIS PASSWORD IMMEDIATELY!");
                System.out.println("==============================================");
            }
        };
    }
}