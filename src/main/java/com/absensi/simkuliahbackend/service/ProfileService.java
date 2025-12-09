package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.request.UpdateProfilePictureRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.ProfileResponse;
import com.absensi.simkuliahbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;

    public ApiResponse<ProfileResponse> getProfile(User user) {
        if (!userRepository.existsById(user.getId())) {
            throw new ApiException(ErrorCode.USER_NOT_FOUND);
        }

        return ApiResponse.<ProfileResponse>builder()
            .message("Success get profile.")
            .data(ProfileResponse.builder()
                .fullName(user.getFullName())
                .identifierNumber(user.getIdentifierNumber())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .roles(user.getRoles())
                .profilePictureUrl(user.getProfilePictureUrl())
                .build())
            .build();
    }

    @Transactional
    public ApiResponse<ProfileResponse> updateProfilePicture(User user, UpdateProfilePictureRequest request) {
        var existingUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));

        existingUser.setProfilePictureUrl(request.profilePictureUrl());

        userRepository.save(existingUser);

        return ApiResponse.<ProfileResponse>builder()
            .message("Success update profile picture.")
            .data(ProfileResponse.builder()
                .fullName(existingUser.getFullName())
                .identifierNumber(existingUser.getIdentifierNumber())
                .email(existingUser.getEmail())
                .phoneNumber(existingUser.getPhoneNumber())
                .roles(existingUser.getRoles())
                .profilePictureUrl(existingUser.getProfilePictureUrl())
                .build())
            .build();
    }
}
