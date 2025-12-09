package com.absensi.simkuliahbackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Builder
public record CreateScheduleRequest(
    @NotNull
    DayOfWeek dayOfWeek,
    @NotBlank
    String classroomName,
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
    int lateToleranceMinutes,
    @NotNull
    UUID courseClassId
) implements Request {
}
