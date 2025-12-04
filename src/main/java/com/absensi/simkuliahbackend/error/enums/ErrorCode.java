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
    AUTH_USER_NOT_STUDENT("USR-005", "User is not student", HttpStatus.BAD_REQUEST),

    // MAIL Exception
    MAIL_SENDING_FAILED("MAIL-001", "Failed to send email", HttpStatus.INTERNAL_SERVER_ERROR),

    // COURSE Exception
    COURSE_ALREADY_EXISTS("COURSE-001", "Course already exists", HttpStatus.CONFLICT),
    COURSE_NOT_FOUND("COURSE-002", "Course not found", HttpStatus.NOT_FOUND),

    // COURSE CLASS Exception
    COURSE_CLASS_NOT_FOUND("CLASS-001", "Course class not found", HttpStatus.NOT_FOUND),

    // SCHEDULE Exception
    SCHEDULE_ALREADY_EXISTS("SCHEDULE-001", "Schedule already exists", HttpStatus.CONFLICT),
    SCHEDULE_CONFLICT("SCHEDULE-002", "Schedule conflict", HttpStatus.CONFLICT),
    SCHEDULE_NOT_FOUND("SCHEDULE-003", "Schedule not found", HttpStatus.NOT_FOUND),
    INVALID_LATE_TOLERANCE("SCHEDULE-004", "Invalid late tolerance", HttpStatus.BAD_REQUEST),

    // ENROLLMENT Exception
    USER_NOT_ENROLLED_COURSE("ENROLLMENT-001", "User not enrolled in course", HttpStatus.BAD_REQUEST),

    // ATTENDANCE SESSION Exception
    SESSION_ALREADY_EXISTS("SESSION-001", "Attendance session already exists", HttpStatus.CONFLICT),
    SESSION_NOT_FOUND("SESSION-002", "Attendance session not found", HttpStatus.NOT_FOUND),
    STUDENT_LOCATION_NOT_ALLOWED("SESSION-003", "Student location not allowed", HttpStatus.BAD_REQUEST),

    // ATTENDANCE Record Exception
    STUDENT_ALREADY_ATTENDANCE("ATTENDANCE-001", "Student already attendance", HttpStatus.CONFLICT),
    ATTENDANCE_RECORD_NOT_FOUND("ATTENDANCE-002", "Attendance record not found", HttpStatus.NOT_FOUND),
    INVALID_OVERRIDE_STATUS("ATTENDANCE-003", "Invalid override status", HttpStatus.BAD_REQUEST),

    // ENROLLMENT Exception
    USER_ALREADY_ENROLLED("ENROLLMENT-001", "User already enrolled", HttpStatus.CONFLICT),

    //
    INVALID_BODY_REQUEST("INVALID-BODY-REQUEST", "Invalid body request", HttpStatus.BAD_REQUEST),

    // RESOURCE ERROR

    STR_FAILED_FILE_UPLOAD("STR-FAILED-FILE-UPLOAD", "TODO", HttpStatus.CONFLICT),
    STR_FAILED_FILE_DELETED("STR-001", "TODO", HttpStatus.CONFLICT),
    STR_FAILED_FILE_GET("STR-001", "TODO", HttpStatus.CONFLICT),
    STR_FAILED_GET_PRESIGNED_URL("STR-001", "TODO", HttpStatus.CONFLICT),
    STR_BUCKET_NOT_ALLOWED("STR-001", "TODO", HttpStatus.CONFLICT),
    STR_FILE_SIZE_TO_LARGE("STR-002", "TODO", HttpStatus.CONFLICT),
    STR_GENERAL_STORAGE_FAILED("STR-002", "TODO", HttpStatus.CONFLICT),
    STR_INVALID_CONTENT_TYPE("STR-003", "Invalid content type", HttpStatus.BAD_REQUEST);


    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
