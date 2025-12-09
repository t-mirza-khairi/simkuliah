package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.AttendanceRecord;
import com.absensi.simkuliahbackend.model.entity.AttendanceRecordLog;
import com.absensi.simkuliahbackend.model.entity.AttendanceSession;
import com.absensi.simkuliahbackend.model.entity.Enrollment;
import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.enums.AttendanceStatus;
import com.absensi.simkuliahbackend.model.request.UpdateAttendanceStatusRequest;
import com.absensi.simkuliahbackend.model.request.updateLateToleranceRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.LecturerCourseClassResponse;
import com.absensi.simkuliahbackend.model.response.LecturerResponse;
import com.absensi.simkuliahbackend.model.response.LecturerScheduleSummaryResponse;
import com.absensi.simkuliahbackend.model.response.LecturerSessionResponse;
import com.absensi.simkuliahbackend.model.response.ManagementScheduleResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.model.response.StudentAttendanceSummary;
import com.absensi.simkuliahbackend.repository.AttendanceRecordLogRepository;
import com.absensi.simkuliahbackend.repository.AttendanceRecordRepository;
import com.absensi.simkuliahbackend.repository.AttendanceSessionRepository;
import com.absensi.simkuliahbackend.repository.CourseClassRepository;
import com.absensi.simkuliahbackend.repository.EnrollmentRepository;
import com.absensi.simkuliahbackend.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LecturerService {

    private final AttendanceRecordRepository attendanceRecordRepository;
    private final AttendanceSessionRepository attendanceSessionRepository;
    private final AttendanceRecordLogRepository attendanceRecordLogRepository;
    private final CourseClassRepository courseClassRepository;
    private final ScheduleRepository scheduleRepository;
    private final EnrollmentRepository enrollmentRepository;

    public PagedResponse<LecturerResponse> getAttendanceBySession(Pageable pageable, UUID sessionId, User user) {
        var session = attendanceSessionRepository.findById(sessionId)
            .orElseThrow(() -> new ApiException(ErrorCode.SESSION_NOT_FOUND));

        var lecturerId = session.getSchedule()
            .getCourseClass().getLecturer().getId();

        if (!user.getId().equals(lecturerId)) {
            throw new ApiException(ErrorCode.USER_IS_NOT_LECTURER);
        }

        var attendances = attendanceRecordRepository.findAllByAttendanceSessionId(session.getId(), pageable);

        var content = attendances.stream()
            .map(attendance -> LecturerResponse.builder()
                .id(attendance.getId())
                .attendanceStatus(attendance.getAttendanceStatus())
                .studentId(attendance.getUser().getId())
                .studentName(attendance.getUser().getFullName())
                .checkInLon(attendance.getCheckInLon())
                .checkInLat(attendance.getCheckInLat())
                .checkInTime(attendance.getCheckInTime())
                .build()
            ).toList();

        return PagedResponse.<LecturerResponse>builder()
            .content(content)
            .size(content.size())
            .totalElements(content.size())
            .last(attendances.isLast())
            .totalPages(attendances.getTotalPages())
            .page(attendances.getNumber())
            .build();
    }

    @Transactional
    public LecturerResponse updateAttendanceStatus(UUID recordId, UpdateAttendanceStatusRequest request, User user) {
        var record = attendanceRecordRepository.findById(recordId)
            .orElseThrow(() -> new ApiException(ErrorCode.ATTENDANCE_RECORD_NOT_FOUND));

        var lecturerId = record.getAttendanceSession()
            .getSchedule().getCourseClass().getLecturer().getId();

        if (!user.getId().equals(lecturerId)) {
            throw new ApiException(ErrorCode.USER_IS_NOT_LECTURER);
        }

        var oldStatus = record.getAttendanceStatus();

        if(oldStatus == AttendanceStatus.PRESENT || oldStatus == AttendanceStatus.LATE){
            throw new ApiException(ErrorCode.INVALID_OVERRIDE_STATUS);
        }

        var attendanceRecordLog = AttendanceRecordLog.builder()
            .newStatus(request.newStatus())
            .oldStatus(record.getAttendanceStatus())
            .reason(request.reason())
            .user(user)
            .build();

        record.setAttendanceStatus(request.newStatus());

        attendanceRecordLogRepository.save(attendanceRecordLog);

        return LecturerResponse.builder()
            .attendanceStatus(record.getAttendanceStatus())
            .checkInTime(record.getCheckInTime())
            .checkInLat(record.getCheckInLat())
            .checkInLon(record.getCheckInLon())
            .studentId(record.getUser().getId())
            .build();
    }

    public LecturerScheduleSummaryResponse getScheduleSummary(UUID scheduleId, User user) {
        var schedule = scheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new ApiException(ErrorCode.SCHEDULE_NOT_FOUND));

        if (!user.getId().equals(schedule.getCourseClass().getLecturer().getId())) {
            throw new ApiException(ErrorCode.USER_IS_NOT_LECTURER);
        }

        var courseClass = schedule.getCourseClass();

        var sessions = attendanceSessionRepository.findByScheduleId(scheduleId);
        var totalMeetings = sessions.size();

        if (totalMeetings == 0) {
            return LecturerScheduleSummaryResponse.builder()
                .courseClassName(courseClass.getName())
                .scheduleId(scheduleId)
                .courseName(courseClass.getCourse().getName())
                .totalMeetings(0)
                .studentSummaries(List.of())
                .build();
        }

        var sessionIds = sessions.stream().map(AttendanceSession::getId).toList();
        var allRecords = attendanceRecordRepository.findByAttendanceSessionIdIn(sessionIds);

        var recordStudent = allRecords.stream()
            .collect(Collectors.groupingBy(AttendanceRecord::getUser));

        var enrolledStudents = enrollmentRepository.findByCourseClassId(courseClass.getId())
            .stream().map(Enrollment::getStudent).toList();

        var studentSummaries = new ArrayList<StudentAttendanceSummary>();
        for (var student : enrolledStudents) {
            var studentRecords = recordStudent.getOrDefault(student, List.of());

            var present = studentRecords.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.PRESENT).count();
            var late = studentRecords.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.LATE).count();
            var absent = studentRecords.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.ABSENT).count();
            var permitted = studentRecords.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.PERMITTED).count();

            var totalAttended = present + late + permitted;
            var percentage = (totalMeetings == 0) ? 0 : ((double) totalAttended / totalMeetings) * 100.0;

            studentSummaries.add(
                StudentAttendanceSummary.builder()
                    .studentId(student.getId())
                    .studentName(student.getFullName())
                    .studentIdentifierNumber(student.getIdentifierNumber())
                    .totalPresent(present)
                    .totalLate(late)
                    .totalPermitted(permitted)
                    .totalAbsent(absent)
                    .attendancePercentage(Math.round(percentage * 100.0) / 100.0)
                    .build()
            );
        }

        return LecturerScheduleSummaryResponse.builder()
            .scheduleId(scheduleId)
            .courseClassName(courseClass.getName())
            .courseName(courseClass.getCourse().getName())
            .totalMeetings(totalMeetings)
            .studentSummaries(studentSummaries)
            .build();
    }

    @Transactional
    public ApiResponse<ManagementScheduleResponse> updateLateTolerance(UUID scheduleId, updateLateToleranceRequest request, User user) {
        var schedule = scheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new ApiException(ErrorCode.SCHEDULE_NOT_FOUND));

        if (!user.getId().equals(schedule.getCourseClass().getLecturer().getId())) {
            throw new ApiException(ErrorCode.USER_IS_NOT_LECTURER);
        }

        var lateTolerance = request.lateToleranceMinutes();

        if (lateTolerance > 60 || lateTolerance < 0) {
            throw new ApiException(ErrorCode.INVALID_LATE_TOLERANCE);
        }

        schedule.setLateToleranceMinutes(lateTolerance);
        var savedSchedule = scheduleRepository.save(schedule);

        return ApiResponse.<ManagementScheduleResponse>builder()
            .message("Success update late tolerance")
            .data(ManagementScheduleResponse.builder()
                .id(savedSchedule.getId())
                .dayOfWeek(savedSchedule.getDayOfWeek())
                .courseName(savedSchedule.getCourseClass().getCourse().getName())
                .startTime(savedSchedule.getStartTime())
                .endTime(savedSchedule.getEndTime())
                .classroomLocationLat(savedSchedule.getClassroomLocationLat())
                .classroomLocationLon(savedSchedule.getClassroomLocationLon())
                .locationRadiusMeters(savedSchedule.getLocationRadiusMeters())
                .lateToleranceMinutes(savedSchedule.getLateToleranceMinutes()) // Kirim nilai baru
                .courseClassId(savedSchedule.getCourseClass().getId())
                .createdAt(savedSchedule.getCreatedAt())
                .updatedAt(savedSchedule.getUpdatedAt())
                .build())
            .build();
    }

    public PagedResponse<LecturerCourseClassResponse> getCourseClassByLecturer(Pageable pageable, User user) {
        var courseClasses = courseClassRepository.findByLecturer(user, pageable);

        var content = courseClasses.stream()
            .map(cc -> LecturerCourseClassResponse.builder()
                .courseId(cc.getCourse().getId())
                .courseClassId(cc.getId())
                .courseName(cc.getCourse().getName())
                .name(cc.getName())
                .credits(cc.getCourse().getCredits())
                .lecturerName(cc.getLecturer().getFullName())
                .lecturerId(cc.getLecturer().getId())
                .createdAt(cc.getCreatedAt())
                .updatedAt(cc.getUpdatedAt())
                .build()
            ).toList();

        return PagedResponse.<LecturerCourseClassResponse>builder()
            .content(content)
            .size(content.size())
            .totalElements(content.size())
            .last(courseClasses.isLast())
            .totalPages(courseClasses.getTotalPages())
            .page(courseClasses.getNumber())
            .build();
    }

    public PagedResponse<LecturerSessionResponse> getAllSessions(UUID courseClassId, Pageable pageable) {
        var sessions = attendanceSessionRepository.findAllSessionsWithRecordsByCourseClassId(courseClassId, pageable);

        var content = sessions.stream()
            .map(session -> LecturerSessionResponse.builder()
                .sessionId(session.getId())
                .scheduleId(session.getSchedule().getId())
                .courseName(session.getSchedule().getCourseClass().getCourse().getName())
                .courseClassName(session.getSchedule().getCourseClass().getName())
                .lecturerName(session.getSchedule().getCourseClass().getLecturer().getFullName())
                .openedAt(session.getOpenedAt())
                .closedAt(session.getClosedAt())
                .sessionDate(session.getSessionDate())
                .classroomLocationLat(session.getSchedule().getClassroomLocationLat())
                .classroomLocationLon(session.getSchedule().getClassroomLocationLon())
                .lateToleranceMinutes(session.getSchedule().getLateToleranceMinutes())
                .locationRadiusMeters(session.getSchedule().getLocationRadiusMeters())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build()
            ).toList();

        return PagedResponse.<LecturerSessionResponse>builder()
            .content(content)
            .size(content.size())
            .totalElements(content.size())
            .last(sessions.isLast())
            .totalPages(sessions.getTotalPages())
            .page(sessions.getNumber())
            .build();
    }
}
