package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

@Builder
public record DashboardAdminResponse(
    long totalStudents,
    long totalLecturers,
    long totalCourses,
    long totalClasses
) implements Response {
}
