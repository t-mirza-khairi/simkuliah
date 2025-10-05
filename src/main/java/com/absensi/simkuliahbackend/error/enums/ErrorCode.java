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
    USER_IS_NOT_LECTURER("USR-003", "User is not lecturer", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND("USR-004", "User not found", HttpStatus.NOT_FOUND),

    // MAIL Exception
    MAIL_SENDING_FAILED("MAIL-001", "Failed to send email", HttpStatus.INTERNAL_SERVER_ERROR),

    // COURSE Exception
    COURSE_ALREADY_EXISTS("COURSE-001", "Course already exists", HttpStatus.CONFLICT),
    COURSE_NOT_FOUND("COURSE-002", "Course not found", HttpStatus.NOT_FOUND),

    // COURSE CLASS Exception
    COURSE_CLASS_NOT_FOUND("CLASS-001", "Course class not found", HttpStatus.NOT_FOUND),

    // SCHEDULE Exception
    SCHEDULE_ALREADY_EXISTS("SCHEDULE-001", "Schedule already exists", HttpStatus.CONFLICT),
    SCHEDULE_CONFLICT("SCHEDULE-002", "Schedule conflict", HttpStatus.CONFLICT);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
