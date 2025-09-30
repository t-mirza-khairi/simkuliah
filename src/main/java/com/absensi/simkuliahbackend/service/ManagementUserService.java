package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.enums.UserRoles;
import com.absensi.simkuliahbackend.model.request.ManagementUserRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.ManagementUserResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.repository.UserRepository;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ManagementUserService {

    private final UserRepository userRepository;
    private final MailSenderService mailSenderService;
    private final PasswordEncoder passwordEncoder;

    public ApiResponse<ManagementUserResponse> createUser(ManagementUserRequest request) throws MessagingException, UnsupportedEncodingException {
        if(userRepository.existsByIdentifierNumber(request.identifierNumber())) {
            throw new ApiException(ErrorCode.USER_ALREADY_EXISTS);
        }

        var user = User.builder()
            .fullName(request.fullName())
            .email(request.email())
            .phoneNumber(request.phoneNumber())
            .identifierNumber(request.identifierNumber())
            .password(passwordEncoder.encode(request.password()))
            .roles(request.roles())
            .isActive(false)
            .isTemporaryPassword(true)
            .roles(UserRoles.STUDENT)
            .activationToken(UUID.randomUUID().toString())
            .activationTokenExpiresAt(LocalDateTime.now().plusMinutes(15))
            .build();

        var savedUser = userRepository.save(user);

        mailSenderService.sendUserVerification(savedUser.getEmail(), savedUser.getActivationToken(), savedUser.getActivationTokenExpiresAt());

        return ApiResponse.<ManagementUserResponse>builder()
            .message("User created successfully. Please check your email for activation")
            .data(ManagementUserResponse.builder()
                .id(savedUser.getId())
                .fullname(savedUser.getFullName())
                .identifierNumber(savedUser.getIdentifierNumber())
                .email(savedUser.getEmail())
                .roles(savedUser.getRoles())
                .build())
            .build();
    }

    public PagedResponse<ManagementUserResponse> getAllUsers(Pageable pageable) {
        var users = userRepository.findAll(pageable);

        var content = users.stream()
            .map(user -> ManagementUserResponse.builder()
                .id(user.getId())
                .fullname(user.getFullName())
                .email(user.getEmail())
                .identifierNumber(user.getIdentifierNumber())
                .roles(user.getRoles())
                .build()
            ).toList();

        return PagedResponse.<ManagementUserResponse>builder()
            .content(content)
            .size(pageable.getPageSize())
            .totalElements(users.getTotalElements())
            .last(users.isLast())
            .page(pageable.getPageNumber())
            .totalPages(users.getTotalPages())
            .build();
    }
}
