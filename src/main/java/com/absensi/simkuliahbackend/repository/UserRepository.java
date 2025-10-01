package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.enums.UserRoles;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByIdentifierNumber(String identifierNumber);

    boolean existsByIdentifierNumber(String identifierNumber);

    boolean existsByRoles(UserRoles role);

    Optional<User> findByActivationToken(String token);

    Optional<User> findByEmail(String email);

    void deletePasswordResetTokenByEmail(String email);

    String id(UUID id);

    void deletePasswordResetTokenById(UUID id);

    Optional<User> findByPasswordResetTokenAndPasswordResetTokenExpiresAtAfter(String resetToken, LocalDateTime now);
}
