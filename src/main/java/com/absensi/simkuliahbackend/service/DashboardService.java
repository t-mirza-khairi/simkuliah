package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.model.enums.UserRoles;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.DashboardAdminResponse;
import com.absensi.simkuliahbackend.model.response.DashboardSessionResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.repository.AttendanceSessionRepository;
import com.absensi.simkuliahbackend.repository.CourseClassRepository;
import com.absensi.simkuliahbackend.repository.CourseRepository;
import com.absensi.simkuliahbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final CourseClassRepository courseClassRepository;
    private final AttendanceSessionRepository attendanceSessionRepository;

    public ApiResponse<DashboardAdminResponse> getDashboardStats(){
        var totalStudents = userRepository.countByRolesAndDeletedAtIsNull(UserRoles.STUDENT);
        var totalLecturers = userRepository.countByRolesAndDeletedAtIsNull(UserRoles.LECTURER);
        var totalCourses = courseRepository.countByDeletedAtIsNull();
        var totalCourseClasses = courseClassRepository.count();

        var stats = DashboardAdminResponse.builder()
            .totalStudents(totalStudents)
            .totalLecturers(totalLecturers)
            .totalCourses(totalCourses)
            .totalClasses(totalCourseClasses)
            .build();

        return ApiResponse.<DashboardAdminResponse>builder()
            .message("Success get dashboard stats")
            .data(stats)
            .build();
    }

    public PagedResponse<DashboardSessionResponse> getTodaySessions(Pageable pageable) {
        var sessions = attendanceSessionRepository.findBySessionDate(LocalDate.now(), pageable);

        var content = sessions.stream()
            .map(session -> DashboardSessionResponse.builder()
                .id(session.getId())
                .scheduleId(session.getSchedule().getId())
                .courseName(session.getSchedule().getCourseClass().getCourse().getName())
                .sessionDate(session.getSessionDate())
                .status(session.getStatus())
                .openedAt(session.getOpenedAt())
                .closedAt(session.getClosedAt())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build()
            ).toList();

        return PagedResponse.<DashboardSessionResponse>builder()
            .content(content)
            .size(pageable.getPageSize())
            .totalElements(sessions.getTotalElements())
            .last(sessions.isLast())
            .totalPages(sessions.getTotalPages())
            .page(pageable.getPageNumber())
            .build();
    }
}
