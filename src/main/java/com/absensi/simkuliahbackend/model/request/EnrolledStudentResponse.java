package com.absensi.simkuliahbackend.model.request;

import com.absensi.simkuliahbackend.model.response.Response;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record EnrolledStudentResponse(
    UUID studentId,
    String studentName,
    String studentIdentifierNumber,
    UUID courseClassId,
    String courseClassName,
    String courseName,
    LocalDateTime enrollmentDate
) implements Response {
}
