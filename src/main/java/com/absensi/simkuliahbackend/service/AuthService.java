package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.config.properties.AuthProperties;
import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.request.ChangePasswordRequest;
import com.absensi.simkuliahbackend.model.request.LoginRequest;
import com.absensi.simkuliahbackend.model.request.RefreshTokenRequest;
import com.absensi.simkuliahbackend.model.request.ResendActivationTokenRequest;
import com.absensi.simkuliahbackend.model.request.ResetPasswordRequest;
import com.absensi.simkuliahbackend.model.request.VerifyOtpRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.AuthResponse;
import com.absensi.simkuliahbackend.model.response.VerifyOtpResponse;
import com.absensi.simkuliahbackend.repository.RefreshTokenRepository;
import com.absensi.simkuliahbackend.repository.UserRepository;
import com.absensi.simkuliahbackend.security.util.JwtService;
import com.absensi.simkuliahbackend.service.factory.RefreshTokenFactory;
import com.absensi.simkuliahbackend.service.util.SecureUtil;
import com.absensi.simkuliahbackend.service.validator.RefreshTokenValidator;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenFactory refreshTokenFactory;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenValidator refreshTokenValidator;
    private final UserRepository userRepository;
    private final AuthProperties authProperties;
    private final MailSenderService mailSenderService;
    private final PasswordEncoder passwordEncoder;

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

    @Transactional
    public RedirectView activationUser(String token) {
        var user = userRepository.findByActivationToken(token)
            .orElseThrow(() -> new ApiException(ErrorCode.AUTH_INVALID_ACTIVATION_TOKEN));

        if (user.isActive()) {
            throw new ApiException(ErrorCode.AUTH_USER_ALREADY_ACTIVATED);
        }

        user.setActive(true);
        userRepository.save(user);

        var authentication = new UsernamePasswordAuthenticationToken(
            user,
            null,
            user.getAuthorities()
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        var accessToken = jwtService.generateToken(user);
        var rawSelectorVerifierToken = refreshTokenFactory.createAndPersistRefreshToken(user);

        var targetUrl = UriComponentsBuilder.fromUriString(authProperties.redirectUrl())
            .queryParam("accessToken", accessToken)
            .queryParam("refreshToken", rawSelectorVerifierToken)
            .build()
            .toUriString();

        return new RedirectView(targetUrl);
    }

    @Transactional
    public void resendActivationToken(@Valid ResendActivationTokenRequest request) throws MessagingException, UnsupportedEncodingException {
        var user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_FOUND));

        if(user.isEnabled()){
            throw new ApiException(ErrorCode.AUTH_USER_ALREADY_ACTIVATED);
        }


        var activationToken = UUID.randomUUID().toString();
        var activationTokenExpirationAt = LocalDateTime.now().plusMinutes(15);

        user.setActivationToken(activationToken);
        user.setActivationTokenExpiresAt(activationTokenExpirationAt);

        userRepository.save(user);

        mailSenderService.sendUserVerification(user.getEmail(), activationToken, activationTokenExpirationAt, user.getFullName());
    }
}
