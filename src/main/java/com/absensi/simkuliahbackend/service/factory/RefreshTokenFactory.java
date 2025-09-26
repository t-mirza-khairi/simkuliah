package com.absensi.simkuliahbackend.service.factory;

import com.absensi.simkuliahbackend.model.entity.RefreshToken;
import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.repository.RefreshTokenRepository;
import com.absensi.simkuliahbackend.security.properties.JwtProperties;
import com.absensi.simkuliahbackend.service.util.SecureUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenFactory {

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProperties jwtProperties;

    public String createAndPersistRefreshToken(User user) {
        refreshTokenRepository.deleteAllByUser(user);
        log.debug("Invalidated old refresh tokens for user '{}'.", user.getFullName());

        var rawToken = SecureUtil.generateSelectorVerifierToken();
        var tokenParts = SecureUtil.parsedSelectorVerifierToken(rawToken);

        var newRefreshToken = new RefreshToken();
        newRefreshToken.setSelector(tokenParts.selector());
        newRefreshToken.setVerifierHash(passwordEncoder.encode(tokenParts.verifier()));
        newRefreshToken.setUser(user);
        newRefreshToken.setExpiryDate(LocalDateTime.now().plus(jwtProperties.refreshExpiration()));


        refreshTokenRepository.save(newRefreshToken);
        log.info("new refresh token created for user '{}'", user.getFullName());
        return rawToken;
    }
}
