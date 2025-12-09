package com.absensi.simkuliahbackend.model.response;

import com.absensi.simkuliahbackend.model.enums.AttendanceStatus;
import com.absensi.simkuliahbackend.model.enums.SessionStatus;
import lombok.Builder;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record LecturerSessionResponse(
    UUID sessionId,
    UUID scheduleId,
    String courseName,
    String courseClassName,
    String lecturerName,
    SessionStatus status,
    AttendanceStatus attendanceStatus,
    LocalDate sessionDate,
    LocalDateTime openedAt,
    LocalDateTime closedAt,
    double classroomLocationLat,
    double classroomLocationLon,
    int locationRadiusMeters,
    int lateToleranceMinutes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) implements Response {
}
