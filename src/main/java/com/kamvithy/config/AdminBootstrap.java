package com.kamvithy.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.kamvithy.model.Role;
import com.kamvithy.model.User;
import com.kamvithy.repository.UserRepository;

@Configuration
public class AdminBootstrap {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Value("${ADMIN_FORCE_RESET:false}")
    private boolean adminForceReset;

    @Bean
    CommandLineRunner ensureAdmin(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
                log.info("AdminBootstrap: ADMIN_EMAIL/ADMIN_PASSWORD not set; skipping admin seeding");
                return; // no bootstrap when not configured
            }
            log.info("AdminBootstrap: ensuring admin user exists for {}", adminEmail);
            users.findByEmail(adminEmail).ifPresentOrElse(u -> {
                boolean changed = false;
                if (u.getRole() != Role.ADMIN) { u.setRole(Role.ADMIN); changed = true; }
                if (!u.isVerified()) { u.setVerified(true); changed = true; }
                if (adminForceReset && adminPassword != null && !adminPassword.isBlank()) {
                    u.setPassword(encoder.encode(adminPassword));
                    changed = true;
                    log.info("AdminBootstrap: password reset enabled via ADMIN_FORCE_RESET for {}", adminEmail);
                }
                if (changed) {
                    users.save(u);
                    log.info("AdminBootstrap: updated existing admin {} (role/verified)", adminEmail);
                } else {
                    log.info("AdminBootstrap: admin {} already up-to-date", adminEmail);
                }
            }, () -> {
                User admin = new User();
                admin.setFullName("Administrator");
                admin.setEmail(adminEmail);
                admin.setPassword(encoder.encode(adminPassword));
                admin.setRole(Role.ADMIN);
                admin.setVerified(true);
                users.save(admin);
                log.info("AdminBootstrap: created admin user {}", adminEmail);
            });
        };
    }
}
