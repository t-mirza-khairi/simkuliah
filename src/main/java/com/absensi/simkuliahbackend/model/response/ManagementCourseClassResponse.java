package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record ManagementCourseClassResponse(
    UUID id,
    UUID courseId,
    UUID lecturerId,
    String semester,
    String name,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) implements Response {
}
