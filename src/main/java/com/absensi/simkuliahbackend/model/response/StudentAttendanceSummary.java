package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record StudentAttendanceSummary(
    UUID studentId,
    String studentName,
    String studentIdentifierNumber,
    long totalPresent,
    long totalLate,
    long totalAbsent,
    long totalPermitted,
    double attendancePercentage
) implements Response {
}
