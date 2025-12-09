package com.absensi.simkuliahbackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Builder
public record UpdateScheduleRequest(
    @NotNull
    DayOfWeek dayOfWeek,
    @NotNull
    LocalTime startTime,
    @NotNull
    LocalTime endTime,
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
