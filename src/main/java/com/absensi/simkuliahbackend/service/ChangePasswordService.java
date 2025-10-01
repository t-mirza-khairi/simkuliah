package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.request.ChangePasswordRequest;
import com.absensi.simkuliahbackend.model.request.ResetPasswordRequest;
import com.absensi.simkuliahbackend.model.request.VerifyOtpRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.VerifyOtpResponse;
import com.absensi.simkuliahbackend.repository.UserRepository;
import com.absensi.simkuliahbackend.service.util.SecureUtil;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChangePasswordService {

    private final UserRepository userRepository;
    private final MailSenderService mailSenderService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ApiResponse changePassword(ChangePasswordRequest request) throws MessagingException, UnsupportedEncodingException {
        var user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_FOUND));

        var otp = SecureUtil.generateSecureOTP();

        user.setPasswordResetToken(otp);
        user.setActivationTokenExpiresAt(LocalDateTime.now().plusMinutes(15));

        userRepository.save(user);

        mailSenderService.sendChangePassword(user.getEmail(), otp);

        return ApiResponse.builder()
            .message("Password change request sent. Please check your email for reset password")
            .build();
    }

    public VerifyOtpResponse verifyChangePasswordOtp(VerifyOtpRequest request) {
        var user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_FOUND));

        var resetToken = SecureUtil.generateSecureToken();
        user.setPasswordResetToken(resetToken);
        user.setPasswordResetTokenExpiresAt(LocalDateTime.now().plusMinutes(15));

        userRepository.save(user);

        log.info("Password reset OTP verified successfully for user: {}", user.getEmail());

        return VerifyOtpResponse.builder()
            .message("Otp verified successfully. Please reset your password.")
            .resetToken(resetToken)
            .build();
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        var resetToken = userRepository.findByPasswordResetTokenAndPasswordResetTokenExpiresAtAfter(
            request.resetToken(),
            LocalDateTime.now()
        ).orElseThrow(() -> new ApiException(ErrorCode.AUTH_INVALID_RESET_TOKEN));

        if(!resetToken.isActive()) {
            userRepository.delete(resetToken);
            throw new ApiException(ErrorCode.AUTH_INVALID_RESET_TOKEN);
        }

        if(passwordEncoder.matches(request.newPassword(), resetToken.getPassword())) {
            throw new ApiException(ErrorCode.AUTH_NEW_PASSWORD_SAME_AS_OLD);
        }

        resetToken.setPassword(passwordEncoder.encode(request.newPassword()));
        resetToken.setTemporaryPassword(false);
        resetToken.setPasswordResetToken(null);
        resetToken.setPasswordResetTokenExpiresAt(null);
        userRepository.save(resetToken);
    }
}
