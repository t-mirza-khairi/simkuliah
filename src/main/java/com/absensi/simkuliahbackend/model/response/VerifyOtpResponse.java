package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

@Builder
public record VerifyOtpResponse(
    String message,
    String resetToken
) implements Response {
}
