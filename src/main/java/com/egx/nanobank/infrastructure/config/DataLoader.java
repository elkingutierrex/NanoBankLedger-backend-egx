package com.egx.nanobank.infrastructure.config;

import com.egx.nanobank.domain.entity.User;
import com.egx.nanobank.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            log.info("Seeding initial data...");
            User user = User.builder()
                    .email("admin@nanobank.com")
                    .name("Admin User")
                    .password("password") // En MVP no hace falta cifrar si no usamos Auth activa
                    .role("ADMIN")
                    .build();
            
            // Queremos forzar el ID para que coincida con el RequestHeader por defecto
            user.setId("user-dev-id");
            userRepository.save(user);
            log.info("User created with ID: {}", user.getId());
        }
    }
}
