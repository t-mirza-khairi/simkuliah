package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.RefreshToken;
import com.absensi.simkuliahbackend.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    void deleteAllByUser(User user);
    Optional<RefreshToken> findBySelector(String selector);
}
