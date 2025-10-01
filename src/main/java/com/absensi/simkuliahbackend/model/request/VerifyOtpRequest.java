package com.absensi.simkuliahbackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

@Builder
public record VerifyOtpRequest(
    @NotBlank
    String email,
    @NotBlank
    @Pattern(regexp = "^\\d{6}")
    String otp
    ) implements Request {
}
