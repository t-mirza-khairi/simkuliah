package com.absensi.simkuliahbackend.model.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record LoginRequest(
    @NotBlank
    String identifierNumber,
    @NotBlank(message = "password cannot be blank")
    @Min(8)
    String password
) implements Request {
}
