package com.absensi.simkuliahbackend.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record ResendActivationTokenRequest(
    @NotBlank
    @Email
    String email
) implements Request {
}
