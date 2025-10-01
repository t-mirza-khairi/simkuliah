package com.absensi.simkuliahbackend.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record ResetPasswordRequest(
    @NotBlank
    String resetToken,
    @NotBlank
    String newPassword
) implements Request {
}
