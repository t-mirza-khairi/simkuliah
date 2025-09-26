package com.absensi.simkuliahbackend.service.validator;

import com.absensi.simkuliahbackend.error.exception.InvalidRefreshTokenException;
import com.absensi.simkuliahbackend.model.entity.RefreshToken;
import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.repository.RefreshTokenRepository;
import jakarta.persistence.Column;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Slf4j
@RequiredArgsConstructor
public class RefreshTokenValidator {

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    public void validate(RefreshToken token, String verifierFromClient){
        if(!passwordEncoder.matches(verifierFromClient, token.getVerifierHash())){
            handleMismatchedVerifier(token.getUser());
        }

        if (token.getExpiryDate().isBefore(LocalDateTime.now())){
            log.warn("Refresh token expired for user: {}", token.getUser().getFullName());
            refreshTokenRepository.delete(token);
            throw new InvalidRefreshTokenException(InvalidRefreshTokenException.Reason.EXPIRED, "invalid refresh token (expired)");
        }
    }

    private void handleMismatchedVerifier(User user) {
        log.warn("Refresh token verifier mismatch for user: {}. All tokens for this user will be invalidated.", user.getFullName());
        refreshTokenRepository.deleteAllByUser(user);
        throw new InvalidRefreshTokenException(InvalidRefreshTokenException.Reason.VERIFIER_MISMATCH, "Invalid refresh token (compromised).");
    }
}
