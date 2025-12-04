package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record LecturerScheduleSummaryResponse(
    UUID scheduleId,
    String courseName,
    String courseClassName,
    int totalMeetings,
    List<StudentAttendanceSummary> studentSummaries
) implements Response {
}
