package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Builder
public record ManagementScheduleResponse(
    UUID id,
    String courseCode,
    DayOfWeek dayOfWeek,
    UUID courseId,
    UUID courseClassId,
    String courseName,
    String courseClassName,
    String classroomName,
    String lecturerName,
    Short credits,
    LocalTime startTime,
    LocalTime endTime,
    double classroomLocationLat,
    double classroomLocationLon,
    int locationRadiusMeters,
    int lateToleranceMinutes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) implements Response {
}
