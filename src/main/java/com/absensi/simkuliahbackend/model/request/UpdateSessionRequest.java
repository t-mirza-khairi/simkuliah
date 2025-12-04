package com.absensi.simkuliahbackend.model.request;

import com.absensi.simkuliahbackend.model.response.Response;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record UpdateSessionRequest(
    @NotNull
    LocalDateTime openedAt,
    @NotNull
    LocalDateTime closedAt,
    @NotNull
    LocalDate sessionDate,
    @NotNull
    UUID scheduleId
) implements Request {
}
