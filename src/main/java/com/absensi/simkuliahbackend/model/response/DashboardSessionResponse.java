package com.absensi.simkuliahbackend.model.response;

import com.absensi.simkuliahbackend.model.enums.SessionStatus;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record DashboardSessionResponse(
    UUID id,
    UUID scheduleId,
    String courseName,
    SessionStatus status,
    LocalDate sessionDate,
    LocalDateTime openedAt,
    LocalDateTime closedAt,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) implements Response {
}
