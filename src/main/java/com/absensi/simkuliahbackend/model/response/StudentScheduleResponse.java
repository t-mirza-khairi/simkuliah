package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

@Builder
public record StudentScheduleResponse(
    UUID courseId,
    UUID courseClassId,
    UUID scheduleId,
    String courseCode,
    String courseName,
    Short credits,
    String courseClassName,
    String lecturerName,
    DayOfWeek dayOfWeek,
    LocalTime startTime,
    LocalTime endTime,
    String classroomName
) {
}
