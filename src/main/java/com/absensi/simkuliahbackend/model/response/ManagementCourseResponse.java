package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record ManagementCourseResponse(
    UUID id,
    String courseCode,
    String name,
    String description,
    Short credits,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) implements Response {
}
