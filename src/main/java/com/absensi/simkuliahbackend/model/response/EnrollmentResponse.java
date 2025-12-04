package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record EnrollmentResponse(
    UUID studentId,
    LocalDateTime enrollmentDate
) implements Response {
}
