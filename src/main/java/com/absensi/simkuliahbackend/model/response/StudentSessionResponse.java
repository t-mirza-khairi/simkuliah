package com.absensi.simkuliahbackend.model.response;

import com.absensi.simkuliahbackend.model.enums.AttendanceStatus;
import com.absensi.simkuliahbackend.model.enums.SessionStatus;
import lombok.Builder;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record StudentSessionResponse(
    UUID sessionId,
    UUID scheduleId,
    String courseName,
    String courseClassName,
    String lecturerName,
    SessionStatus status,
    AttendanceStatus attendanceStatus,
    LocalDateTime openedAt,
    LocalDateTime closedAt,
    double classroomLocationLat,
    double classroomLocationLon,
    int locationRadiusMeters,
    int lateToleranceMinutes
) implements Response {
}
