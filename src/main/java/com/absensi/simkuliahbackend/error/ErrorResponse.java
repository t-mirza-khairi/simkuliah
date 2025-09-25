package com.absensi.simkuliahbackend.error;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ErrorResponse(
    LocalDateTime timestamp,
    String code,
    String message,
    String path
) {
}
