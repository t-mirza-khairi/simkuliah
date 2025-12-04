package com.absensi.simkuliahbackend.model.response;

import com.absensi.simkuliahbackend.model.entity.CourseClass;
import lombok.Builder;

import java.util.UUID;

@Builder
public record AttendanceSummaryResponse(
    UUID courseClassId,
    String courseName,
    String courseClassName,
    String lecturerName,
    int totalMeetings,
    long totalPresent,
    long totalLate,
    long totalAbsent,
    long totalPermitted,
    double attendancePercentage
) implements Response {
//    public
}
