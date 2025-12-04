package com.absensi.simkuliahbackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

@Builder
public record UpdateScheduleRequest(
    @NotNull
    DayOfWeek dayOfWeek,
    @NotNull
    LocalDateTime startTime,
    @NotNull
    LocalDateTime endTime,
    @NotNull
    double classroomLocationLat,
    @NotNull
    double classroomLocationLon,
    @NotNull
    int locationRadiusMeters,
    @NotNull
    int lateToleranceMinutes
) implements Request {
}
