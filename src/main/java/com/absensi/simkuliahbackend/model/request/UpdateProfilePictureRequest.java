package com.absensi.simkuliahbackend.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record UpdateProfilePictureRequest(
    @NotBlank
    String profilePictureUrl
) implements Request {
}
