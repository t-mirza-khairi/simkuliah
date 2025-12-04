package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record EnrolledCourseClassResponse(
    UUID courseClassId,
    String courseClassName,
    String courseName,
    String lecturerName,
    UUID studentId,
    String studentName,
    String identifierNumber,
    LocalDateTime enrollmentDate
) implements Response {
}
