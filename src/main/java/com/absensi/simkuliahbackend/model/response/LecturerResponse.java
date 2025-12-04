package com.absensi.simkuliahbackend.model.response;

import com.absensi.simkuliahbackend.model.enums.AttendanceStatus;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record LecturerResponse(
    AttendanceStatus attendanceStatus,
    LocalDateTime checkInTime,
    double checkInLat,
    double checkInLon,
    UUID studentId
) implements Response {
}
