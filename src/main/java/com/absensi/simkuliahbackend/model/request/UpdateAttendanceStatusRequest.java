package com.absensi.simkuliahbackend.model.request;

import com.absensi.simkuliahbackend.model.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record UpdateAttendanceStatusRequest(
    @NotNull
    AttendanceStatus newStatus,
    String reason
) implements Request {
}
