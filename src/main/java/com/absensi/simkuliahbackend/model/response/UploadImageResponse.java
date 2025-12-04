package com.absensi.simkuliahbackend.model.response;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record UploadImageResponse(
    @NotBlank
    String publicUrl
) {
}
