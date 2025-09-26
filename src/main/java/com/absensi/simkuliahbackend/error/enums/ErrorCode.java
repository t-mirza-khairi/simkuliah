package com.absensi.simkuliahbackend.error.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
@Getter
public enum ErrorCode {

    // GENERAL EXCEPTION
    INTERNAL_SERVER_ERROR("GNR-001", "Internal Server Error", HttpStatus.INTERNAL_SERVER_ERROR),

    // AUTH Exception
    AUTH_INVALID_REFRESH_TOKEN("JWT-001", "Invalid refresh token", HttpStatus.UNAUTHORIZED),
    ;

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
