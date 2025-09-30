package com.absensi.simkuliahbackend.config;

import com.absensi.simkuliahbackend.config.properties.InitialAdminProperties;
import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.enums.UserRoles;
import com.absensi.simkuliahbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class AdminUserInitializer implements CommandLineRunner {

    private final InitialAdminProperties initialAdminProperties;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.existsByRoles(UserRoles.ADMIN)){
            log.info("Admin user already exists. Skipping initial user creation");
            return;
        }

        log.info("No Admin User found. Creating admin user");

        var initialUser = User.builder()
            .email(initialAdminProperties.email())
            .fullName(initialAdminProperties.fullName())
            .password(passwordEncoder.encode(initialAdminProperties.password()))
            .isActive(true)
            .isTemporaryPassword(false)
            .roles(UserRoles.ADMIN)
            .phoneNumber(initialAdminProperties.phoneNumber())
            .identifierNumber(initialAdminProperties.identifierNumber())
            .build();
        userRepository.save(initialUser);
        log.info("Initial admin user '{}' created successfully", initialUser.getFullName());
    }
}
