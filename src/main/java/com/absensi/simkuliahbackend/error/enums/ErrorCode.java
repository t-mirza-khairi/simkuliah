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
    AUTH_INVALID_ACTIVATION_TOKEN("JWT-002", "Invalid activation token", HttpStatus.UNAUTHORIZED),
    AUTH_USER_NOT_FOUND("USR-001", "User not found", HttpStatus.NOT_FOUND),
    AUTH_INVALID_RESET_TOKEN("USR-002", "Invalid reset token", HttpStatus.BAD_REQUEST),
    AUTH_NEW_PASSWORD_SAME_AS_OLD("USR-003", "New password same as old", HttpStatus.BAD_REQUEST),

    // USER Exception
    USER_ALREADY_EXISTS("USR-001", "User already exists", HttpStatus.CONFLICT),
    AUTH_USER_ALREADY_ACTIVATED("USR-002", "User already activated", HttpStatus.CONFLICT),

    // MAIL Exception
    MAIL_SENDING_FAILED("MAIL-001", "Failed to send email", HttpStatus.INTERNAL_SERVER_ERROR)
    ;

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
