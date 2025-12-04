package com.absensi.simkuliahbackend.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder
public record AttendanceRequest(
    @NotNull
    UUID sessionId,
    @NotNull
    double locationLat,
    @NotNull
    double locationLon
) implements Request {
}
