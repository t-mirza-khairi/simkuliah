package com.absensi.simkuliahbackend.controller;

import com.absensi.simkuliahbackend.model.request.ChangePasswordRequest;
import com.absensi.simkuliahbackend.model.request.LoginRequest;
import com.absensi.simkuliahbackend.model.request.RefreshTokenRequest;
import com.absensi.simkuliahbackend.model.request.ResendActivationTokenRequest;
import com.absensi.simkuliahbackend.model.request.ResetPasswordRequest;
import com.absensi.simkuliahbackend.model.request.VerifyOtpRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.AuthResponse;
import com.absensi.simkuliahbackend.model.response.VerifyOtpResponse;
import com.absensi.simkuliahbackend.service.AuthService;
import com.absensi.simkuliahbackend.service.ChangePasswordService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.view.RedirectView;

import java.io.UnsupportedEncodingException;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final ChangePasswordService changePasswordService;

    @ResponseBody
    @PostMapping(
        path = "/login",
        produces = MediaType.APPLICATION_JSON_VALUE,
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<AuthResponse>> login(
        @RequestBody @Valid LoginRequest request
    ) {
        return ResponseEntity.ok(authService.login(request));
    }

    @ResponseBody
    @PostMapping(
        path = "/refresh",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@RequestBody @Valid RefreshTokenRequest request){
        return ResponseEntity.ok(authService.refresh(request));
    }

    @GetMapping("/activation")
    public RedirectView activationUser(@RequestParam String token){
        return authService.activationUser(token);
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(@RequestBody @Valid ChangePasswordRequest request) throws MessagingException, UnsupportedEncodingException {
        return ResponseEntity.ok(changePasswordService.changePassword(request));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<VerifyOtpResponse> verifyChangePasswordOtp(@RequestBody @Valid VerifyOtpRequest request) {
        return ResponseEntity.ok(changePasswordService.verifyChangePasswordOtp(request));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@RequestBody @Valid ResetPasswordRequest request) {
        changePasswordService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/resend-token")
    public ResponseEntity<Void> resendActivationToken(
        @RequestBody @Valid ResendActivationTokenRequest request
    ) throws MessagingException, UnsupportedEncodingException {
        authService.resendActivationToken(request);
        return ResponseEntity.noContent().build();
    }
}
