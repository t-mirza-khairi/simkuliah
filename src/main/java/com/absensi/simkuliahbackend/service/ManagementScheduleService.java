package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.Schedule;
import com.absensi.simkuliahbackend.model.request.CreateScheduleRequest;
import com.absensi.simkuliahbackend.model.request.UpdateScheduleRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.ManagementScheduleResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.repository.CourseClassRepository;
import com.absensi.simkuliahbackend.repository.ScheduleRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ManagementScheduleService {

    private final CourseClassRepository courseClassRepository;
    private final ScheduleRepository scheduleRepository;

    @Transactional
    public ApiResponse<ManagementScheduleResponse> createSchedule(CreateScheduleRequest request) {
        var courseClass = courseClassRepository.findById(request.courseClassId())
            .orElseThrow(() -> new ApiException(ErrorCode.COURSE_NOT_FOUND));

        if (scheduleRepository.existsByDayOfWeekAndStartTimeAndEndTimeAndCourseClass(request.dayOfWeek(), request.startTime(), request.endTime(), courseClass)) {
            throw new ApiException(ErrorCode.SCHEDULE_ALREADY_EXISTS);
        }

        if (scheduleRepository.existsScheduleConflict(request.dayOfWeek(),
            request.startTime(), request.endTime(), request.classroomLocationLat(),
            request.classroomLocationLon())) {
            throw new ApiException(ErrorCode.SCHEDULE_CONFLICT);
        }

        var schedule = Schedule.builder()
            .dayOfWeek(request.dayOfWeek())
            .classroomName(request.classroomName())
            .startTime(request.startTime())
            .endTime(request.endTime())
            .classroomLocationLat(request.classroomLocationLat())
            .classroomLocationLon(request.classroomLocationLon())
            .locationRadiusMeters(request.locationRadiusMeters())
            .lateToleranceMinutes(request.lateToleranceMinutes())
            .courseClass(courseClass)
            .build();

        scheduleRepository.save(schedule);

        return ApiResponse.<ManagementScheduleResponse>builder()
            .message("Success create new Schedule")
            .data(ManagementScheduleResponse.builder()
                .id(schedule.getId())
                .courseCode(schedule.getCourseClass().getCourse().getCourseCode())
                .dayOfWeek(schedule.getDayOfWeek())
                .classroomName(schedule.getClassroomName())
                .lecturerName(schedule.getCourseClass().getLecturer().getFullName())
                .credits(schedule.getCourseClass().getCourse().getCredits())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .classroomLocationLat(schedule.getClassroomLocationLat())
                .classroomLocationLon(schedule.getClassroomLocationLon())
                .courseClassId(schedule.getCourseClass().getId())
                .lateToleranceMinutes(schedule.getLateToleranceMinutes())
                .locationRadiusMeters(schedule.getLocationRadiusMeters())
                .createdAt(schedule.getCreatedAt())
                .updatedAt(schedule.getUpdatedAt())
                .build())
            .build();
    }

    public PagedResponse<ManagementScheduleResponse> getAllSchedules(Pageable pageable) {
        var schedules = scheduleRepository.findAll(pageable);

        var content = schedules.stream()
            .map(schedule -> ManagementScheduleResponse.builder()
                .id(schedule.getId())
                .courseCode(schedule.getCourseClass().getCourse().getCourseCode())
                .courseClassId(schedule.getCourseClass().getId())
                .courseId(schedule.getCourseClass().getCourse().getId())
                .credits(schedule.getCourseClass().getCourse().getCredits())
                .courseName(schedule.getCourseClass().getCourse().getName())
                .courseClassName(schedule.getCourseClass().getName())
                .classroomName(schedule.getClassroomName())
                .lecturerName(schedule.getCourseClass().getLecturer().getFullName())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .dayOfWeek(schedule.getDayOfWeek())
                .classroomLocationLat(schedule.getClassroomLocationLat())
                .classroomLocationLon(schedule.getClassroomLocationLon())
                .lateToleranceMinutes(schedule.getLateToleranceMinutes())
                .locationRadiusMeters(schedule.getLocationRadiusMeters())
                .createdAt(schedule.getCreatedAt())
                .updatedAt(schedule.getUpdatedAt())
                .build()
            ).toList();

        return PagedResponse.<ManagementScheduleResponse>builder()
            .content(content)
            .size(pageable.getPageSize())
            .totalElements(schedules.getTotalElements())
            .last(schedules.isLast())
            .page(pageable.getPageNumber())
            .totalPages(schedules.getTotalPages())
            .build();
    }

    public ApiResponse<ManagementScheduleResponse> getScheduleById(UUID id) {
        var schedule = scheduleRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.SCHEDULE_NOT_FOUND));

        return ApiResponse.<ManagementScheduleResponse>builder()
            .message("Success get schedule")
            .data(ManagementScheduleResponse.builder()
                .id(schedule.getId())
                .courseCode(schedule.getCourseClass().getCourse().getCourseCode())
                .courseClassId(schedule.getCourseClass().getId())
                .courseId(schedule.getCourseClass().getCourse().getId())
                .credits(schedule.getCourseClass().getCourse().getCredits())
                .courseName(schedule.getCourseClass().getCourse().getName())
                .courseClassName(schedule.getCourseClass().getName())
                .classroomName(schedule.getClassroomName())
                .lecturerName(schedule.getCourseClass().getLecturer().getFullName())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .dayOfWeek(schedule.getDayOfWeek())
                .classroomLocationLat(schedule.getClassroomLocationLat())
                .classroomLocationLon(schedule.getClassroomLocationLon())
                .lateToleranceMinutes(schedule.getLateToleranceMinutes())
                .locationRadiusMeters(schedule.getLocationRadiusMeters())
                .createdAt(schedule.getCreatedAt())
                .updatedAt(schedule.getUpdatedAt())
                .build())
            .build();
    }


    @Transactional
    public ApiResponse<ManagementScheduleResponse> updateSchedule(UUID id, @Valid UpdateScheduleRequest request) {
        var schedule = scheduleRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.SCHEDULE_NOT_FOUND));

        schedule.setDayOfWeek(request.dayOfWeek());
        schedule.setStartTime(request.startTime());
        schedule.setEndTime(request.endTime());
        schedule.setClassroomLocationLat(request.classroomLocationLat());
        schedule.setClassroomLocationLon(request.classroomLocationLon());
        schedule.setLateToleranceMinutes(request.lateToleranceMinutes());
        schedule.setLocationRadiusMeters(request.locationRadiusMeters());

        scheduleRepository.save(schedule);

        return ApiResponse.<ManagementScheduleResponse>builder()
            .message("Success update schedule.")
            .data(ManagementScheduleResponse.builder()
                .id(schedule.getId())
                .courseCode(schedule.getCourseClass().getCourse().getCourseCode())
                .courseClassId(schedule.getCourseClass().getId())
                .courseId(schedule.getCourseClass().getCourse().getId())
                .credits(schedule.getCourseClass().getCourse().getCredits())
                .courseName(schedule.getCourseClass().getCourse().getName())
                .courseClassName(schedule.getCourseClass().getName())
                .classroomName(schedule.getClassroomName())
                .lecturerName(schedule.getCourseClass().getLecturer().getFullName())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .dayOfWeek(schedule.getDayOfWeek())
                .classroomLocationLat(schedule.getClassroomLocationLat())
                .classroomLocationLon(schedule.getClassroomLocationLon())
                .lateToleranceMinutes(schedule.getLateToleranceMinutes())
                .locationRadiusMeters(schedule.getLocationRadiusMeters())
                .createdAt(schedule.getCreatedAt())
                .updatedAt(schedule.getUpdatedAt())
                .build())
            .build();
    }

    @Transactional
    public void deleteSchedule(UUID id) {
        var schedule = scheduleRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.SCHEDULE_NOT_FOUND));

        scheduleRepository.delete(schedule);
    }
}
