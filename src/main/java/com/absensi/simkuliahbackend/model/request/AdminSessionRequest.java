package com.absensi.simkuliahbackend.model.request;

import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record AdminSessionRequest(
    UUID scheduleId,
    LocalDate sessionDate,
    LocalDateTime openedAt,
    LocalDateTime closedAt
) implements Request {
}
