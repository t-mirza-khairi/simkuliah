package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

@Builder
public record AuthResponse(
    String accessToken,
    String refreshToken
) implements Response {
}
