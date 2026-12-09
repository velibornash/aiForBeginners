package com.aiforbeginners.course.config;

import com.aiforbeginners.course.model.Role;
import com.aiforbeginners.course.model.User;
import com.aiforbeginners.course.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(User.builder()
                    .firstName("AI")
                    .lastName("Administrator")
                    .email("admin@ai-beginners.local")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build());

            userRepository.save(User.builder()
                    .firstName("AI")
                    .lastName("User")
                    .email("user@ai-beginners.local")
                    .password(passwordEncoder.encode("user123"))
                    .role(Role.USER)
                    .enabled(true)
                    .build());
        }
    }
}
