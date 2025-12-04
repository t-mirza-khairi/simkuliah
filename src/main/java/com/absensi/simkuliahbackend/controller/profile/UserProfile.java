package com.absensi.simkuliahbackend.controller.profile;

import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.request.UpdateProfilePictureRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.ProfileResponse;
import com.absensi.simkuliahbackend.model.response.UploadImageResponse;
import com.absensi.simkuliahbackend.service.ImageService;
import com.absensi.simkuliahbackend.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/profile")
@PreAuthorize("hasAnyAuthority('ADMIN', 'STUDENT', 'LECTURER')")
public class UserProfile {

    private final ImageService imageService;
    private final ProfileService profileService;

    @GetMapping(
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<ProfileResponse>> getProfile(
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(profileService.getProfile(user));
    }

    @PutMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<ProfileResponse>> updateProfilePicture(
        @AuthenticationPrincipal User user,
        @RequestBody UpdateProfilePictureRequest request
    ){
        return ResponseEntity.ok(profileService.updateProfilePicture(user, request));
    }

    @PostMapping(
        path = "/images",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<UploadImageResponse> uploadImage(
        @RequestParam("file") MultipartFile imageFile
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(imageService.uploadImage(imageFile));
    }
}
