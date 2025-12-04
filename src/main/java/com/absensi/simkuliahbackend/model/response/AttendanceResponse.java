package com.absensi.simkuliahbackend.model.response;

import com.absensi.simkuliahbackend.model.enums.AttendanceStatus;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record AttendanceResponse(
    UUID id,
    AttendanceStatus attendanceStatus,
    LocalDateTime checkInTime,
    double checkInLat,
    double checkInLon
) implements Response {
}
