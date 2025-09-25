package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByIdentifierNumber(String identifierNumber);

    String id(UUID id);
}
