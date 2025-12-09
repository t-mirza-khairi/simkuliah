package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.enums.UserRoles;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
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

    Optional<User> findByIdAndDeletedAtIsNull(UUID id);

    @Modifying
    @Query("UPDATE User u SET u.deletedAt = CURRENT TIMESTAMP WHERE u.id = :id")
    void softDelete(@Param("id") UUID id);


    Page<User> findByDeletedAtIsNull(Pageable pageable);

    boolean existsByIdAndDeletedAtNotNull(UUID id);

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END " +
        "FROM User u WHERE u.id = :userId AND u.roles = 'LECTURER'")
    boolean existsByIdAndRolesIsLecturer(@Param("userId") UUID id);

    @Query(
        """
        SELECT u.profilePictureUrl FROM User u WHERE u.profilePictureUrl IS NOT NULL
    """
    )
    List<String> findAllProfilePictureUrls();

    long countByRolesAndDeletedAtIsNull(UserRoles role);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.activationToken = NULL, u.activationTokenExpiresAt = NULL WHERE u.id = :userId")
    void removeActivationToken(@Param("userId") UUID userId);
}
