package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.enums.UserRoles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByIdentifierNumber(String identifierNumber);

    boolean existsByIdentifierNumber(String identifierNumber);

    boolean existsByRoles(UserRoles role);

    Optional<User> findByActivationToken(String token);

    String id(UUID id);
}
