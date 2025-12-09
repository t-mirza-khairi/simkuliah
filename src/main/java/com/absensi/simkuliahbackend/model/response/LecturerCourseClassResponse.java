package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record LecturerCourseClassResponse(
    UUID courseId,
    UUID courseClassId,
    UUID lecturerId,
    String lecturerName,
    String name,
    String courseName,
    Short credits,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) implements Response {
}
