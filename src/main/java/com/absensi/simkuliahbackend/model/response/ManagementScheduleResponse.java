package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record ManagementScheduleResponse(
    UUID id,
    DayOfWeek dayOfWeek,
    LocalDateTime startTime,
    LocalDateTime endTime,
    double classroomLocationLat,
    double classroomLocationLon,
    int locationRadiusMeters,
    int lateToleranceMinutes,
    UUID courseClassId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) implements Response {
}
