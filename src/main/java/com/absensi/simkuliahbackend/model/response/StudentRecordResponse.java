package com.absensi.simkuliahbackend.model.response;

import com.absensi.simkuliahbackend.model.enums.AttendanceStatus;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record StudentRecordResponse(
    UUID sessionId,
    UUID scheduleId,
    String courseName,
    String courseClassName,
    String lecturerName,
    AttendanceStatus attendanceStatus,
    LocalDateTime openedAt,
    LocalDateTime closedAt
    ) implements Response {
}
