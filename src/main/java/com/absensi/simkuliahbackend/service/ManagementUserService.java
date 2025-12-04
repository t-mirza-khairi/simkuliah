package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.enums.UserRoles;
import com.absensi.simkuliahbackend.model.request.ManagementUserRequest;
import com.absensi.simkuliahbackend.model.request.UpdateUserRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.ManagementUserResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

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
            .profilePictureUrl(null)
            .isActive(false)
            .isTemporaryPassword(true)
            .activationToken(UUID.randomUUID().toString())
            .activationTokenExpiresAt(LocalDateTime.now().plusMinutes(15))
            .build();

        var savedUser = userRepository.save(user);

        mailSenderService.sendUserVerification(savedUser.getEmail(), savedUser.getActivationToken(), savedUser.getActivationTokenExpiresAt());

        return ApiResponse.<ManagementUserResponse>builder()
            .message("User created successfully. Please check your email for activation")
            .data(ManagementUserResponse.builder()
                .id(savedUser.getId())
                .fullName(savedUser.getFullName())
                .identifierNumber(savedUser.getIdentifierNumber())
                .email(savedUser.getEmail())
                .roles(savedUser.getRoles())
                .phoneNumber(user.getPhoneNumber())
                .profilePictureUrl(user.getProfilePictureUrl())
                .isActive(user.isActive())
                .createdAt(savedUser.getCreatedAt())
                .updatedAt(savedUser.getUpdatedAt())
                .build())
            .build();
    }

    public PagedResponse<ManagementUserResponse> getAllUsers(Pageable pageable) {
        var users = userRepository.findByDeletedAtIsNull(pageable);

        var content = users.stream()
            .map(user -> ManagementUserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .identifierNumber(user.getIdentifierNumber())
                .roles(user.getRoles())
                .phoneNumber(user.getPhoneNumber())
                .profilePictureUrl(user.getProfilePictureUrl())
                .isActive(user.isActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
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

    @Transactional
    public ApiResponse<ManagementUserResponse> updateUser(UpdateUserRequest request, UUID id) {
        var user = userRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_FOUND));

        if (userRepository.existsByIdAndDeletedAtNotNull(id)) {
            user.setDeletedAt(null);
        }

        if(userRepository.existsByIdentifierNumber(request.identifierNumber())) {
            throw new ApiException(ErrorCode.USER_ALREADY_EXISTS);
        }

        updateIfPresent(request.fullName(), user::setFullName);
        updateIfPresent(request.identifierNumber(), user::setIdentifierNumber);
        userRepository.save(user);

        return ApiResponse.<ManagementUserResponse>builder()
            .message("User updated successfully")
            .data(ManagementUserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .identifierNumber(user.getIdentifierNumber())
                .roles(user.getRoles())
                .phoneNumber(user.getPhoneNumber())
                .profilePictureUrl(user.getProfilePictureUrl())
                .isActive(user.isActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build())
            .build();
    }

    public ApiResponse<ManagementUserResponse> getUserById(UUID id) {
        var user = userRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_FOUND));

        return ApiResponse.<ManagementUserResponse>builder()
            .message("Success get user")
            .data(ManagementUserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .identifierNumber(user.getIdentifierNumber())
                .roles(user.getRoles())
                .phoneNumber(user.getPhoneNumber())
                .profilePictureUrl(user.getProfilePictureUrl())
                .isActive(user.isActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build())
            .build();
    }


    @Transactional
    public ApiResponse deleteUser(UUID id) {
        var user = userRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_FOUND));

        userRepository.softDelete(user.getId());

        return ApiResponse.builder()
            .message("User deleted successfully")
            .build();
    }

    private void updateIfPresent(String value, Consumer<String> setter) {
        if(value != null && !value.trim().isEmpty()) {
            setter.accept(value);
        }
    }

    private <T> void updateIfNotNull(T value,  Consumer<T> setter) {
        Optional.ofNullable(value).ifPresent(setter);
    }
}
