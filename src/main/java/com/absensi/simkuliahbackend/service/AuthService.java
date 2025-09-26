package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.request.LoginRequest;
import com.absensi.simkuliahbackend.model.request.RefreshTokenRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.AuthResponse;
import com.absensi.simkuliahbackend.repository.RefreshTokenRepository;
import com.absensi.simkuliahbackend.security.util.JwtService;
import com.absensi.simkuliahbackend.service.factory.RefreshTokenFactory;
import com.absensi.simkuliahbackend.service.util.SecureUtil;
import com.absensi.simkuliahbackend.service.validator.RefreshTokenValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenFactory refreshTokenFactory;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenValidator refreshTokenValidator;

    @Transactional
    public ApiResponse<AuthResponse> login(LoginRequest request) {
        var authenticate = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.identifierNumber(), request.password())
        );

        SecurityContextHolder.getContext().setAuthentication(authenticate);

        var user = (User) authenticate.getPrincipal();
        var accessToken = jwtService.generateToken(user);
        var rawSelectorVerifierToken = refreshTokenFactory.createAndPersistRefreshToken(user);


        return ApiResponse.<AuthResponse>builder()
            .message("Login Success")
            .data(AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawSelectorVerifierToken)
                .build())
            .build();
    }

    @Transactional
    public ApiResponse<AuthResponse> refresh(RefreshTokenRequest request) {
        var clientTokenParts = SecureUtil.parsedSelectorVerifierToken(
            request.refreshToken()
        );

        var matchedTokenEntity = refreshTokenRepository.findBySelector(clientTokenParts.selector())
            .orElseThrow(() -> new ApiException(ErrorCode.AUTH_INVALID_REFRESH_TOKEN, "Invalid or expired refresh token"));

        refreshTokenValidator.validate(matchedTokenEntity, clientTokenParts.verifier());
        refreshTokenRepository.delete(matchedTokenEntity);

        var user = matchedTokenEntity.getUser();
        var newAccessToken = jwtService.generateToken(user);
        var newRawRefreshToken = refreshTokenFactory.createAndPersistRefreshToken(user);

        return ApiResponse.<AuthResponse>builder()
            .message("Success create new refresh token")
            .data(AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRawRefreshToken)
                .build())
            .build();
    }
}
