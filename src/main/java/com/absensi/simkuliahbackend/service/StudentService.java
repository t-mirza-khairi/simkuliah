package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.AttendanceRecord;
import com.absensi.simkuliahbackend.model.entity.AttendanceSession;
import com.absensi.simkuliahbackend.model.entity.Enrollment;
import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.enums.AttendanceStatus;
import com.absensi.simkuliahbackend.model.enums.SessionStatus;
import com.absensi.simkuliahbackend.model.request.AttendanceRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.AttendanceResponse;
import com.absensi.simkuliahbackend.model.response.AttendanceSummaryResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.model.response.StudentRecordResponse;
import com.absensi.simkuliahbackend.model.response.StudentScheduleResponse;
import com.absensi.simkuliahbackend.model.response.StudentSessionResponse;
import com.absensi.simkuliahbackend.repository.AttendanceRecordRepository;
import com.absensi.simkuliahbackend.repository.AttendanceSessionRepository;
import com.absensi.simkuliahbackend.repository.EnrollmentRepository;
import com.absensi.simkuliahbackend.repository.ScheduleRepository;
import com.absensi.simkuliahbackend.repository.UserRepository;
import com.absensi.simkuliahbackend.service.util.LocationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final AttendanceSessionRepository attendanceSessionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final ScheduleRepository scheduleRepository;
    private final UserRepository userRepository;

    public PagedResponse<StudentSessionResponse> getAttendanceToday(Pageable pageable, User user) {
        var date = LocalDate.now();
        var now = LocalDateTime.now();

        var enrollments = enrollmentRepository.findByStudentId(user.getId());

        var courseClassIds = enrollments.stream()
            .map(enrollment -> enrollment.getCourseClass().getId())
            .collect(Collectors.toList());

        var sessions = attendanceSessionRepository.findCourseClassIdsAndDate(courseClassIds, date, pageable);

        var content = sessions.stream()
            .map(session -> {
                var status = (now.isBefore(session.getOpenedAt()) | now.isAfter(session.getClosedAt())
                    ? SessionStatus.CLOSE : SessionStatus.OPEN);

                return StudentSessionResponse.builder()
                    .sessionId(session.getId())
                    .scheduleId(session.getSchedule().getId())
                    .status(status)
                    .openedAt(session.getOpenedAt())
                    .closedAt(session.getClosedAt())
                    .lecturerName(session.getSchedule().getCourseClass().getLecturer().getFullName())
                    .courseName(session.getSchedule().getCourseClass().getCourse().getName())
                    .courseClassName(session.getSchedule().getCourseClass().getName())
                    .lateToleranceMinutes(session.getSchedule().getLateToleranceMinutes())
                    .locationRadiusMeters(session.getSchedule().getLocationRadiusMeters())
                    .classroomLocationLon(session.getSchedule().getClassroomLocationLon())
                    .classroomLocationLat(session.getSchedule().getClassroomLocationLat())
                    .build();
            }).toList();

        return PagedResponse.<StudentSessionResponse>builder()
            .content(content)
            .size(pageable.getPageSize())
            .totalElements(sessions.getTotalElements())
            .last(sessions.isLast())
            .page(pageable.getPageNumber())
            .totalPages(sessions.getTotalPages())
            .build();
    }

    @Transactional
    public ApiResponse<AttendanceResponse> attendance(AttendanceRequest request, User user) {
        var session = attendanceSessionRepository.findByIdAndStatus(request.sessionId(), SessionStatus.OPEN)
            .orElseThrow(() -> new ApiException(ErrorCode.SESSION_NOT_FOUND));

        if(attendanceRecordRepository.existsByAttendanceSessionAndUser(session, user)) {
            throw new ApiException(ErrorCode.STUDENT_ALREADY_ATTENDANCE);
        }

        var targetCourseClass = session.getSchedule().getCourseClass().getId();

        var isEnrolled = enrollmentRepository.existsByStudentIdAndCourseClassId(user.getId(), targetCourseClass);

        if (!isEnrolled) {
            throw new ApiException(ErrorCode.USER_NOT_ENROLLED_COURSE);
        }

        // Student Location Validation
        var schedule = session.getSchedule();
        var classroomLat = schedule.getClassroomLocationLat();
        var classroomLon = schedule.getClassroomLocationLon();
        var allowedRadius = schedule.getLocationRadiusMeters();

        var studentLat = request.locationLat();
        var studentLon = request.locationLon();

        var distance = LocationUtil.calculateDistance(studentLat, studentLon, classroomLat, classroomLon);

        if (distance > allowedRadius) {
            throw new ApiException(ErrorCode.STUDENT_LOCATION_NOT_ALLOWED);
        }

        // Validate check in time
        var openedAt = session.getOpenedAt();
        var toleranceMinutes = openedAt.plusMinutes(schedule.getLateToleranceMinutes());
        var checkInTime = LocalDateTime.now();
        var isLate = checkInTime.isAfter(toleranceMinutes);

        // Build attendance
        var attendanceRecord = AttendanceRecord.builder()
            .attendanceStatus(isLate ? AttendanceStatus.LATE : AttendanceStatus.PRESENT)
            .attendanceSession(session)
            .checkInTime(checkInTime)
            .checkInLat(studentLat)
            .checkInLon(studentLon)
            .user(user)
            .build();

        attendanceRecordRepository.save(attendanceRecord);

        return ApiResponse.<AttendanceResponse>builder()
            .message("Attendance success")
            .data(AttendanceResponse.builder()
                .id(attendanceRecord.getId())
                .attendanceStatus(attendanceRecord.getAttendanceStatus())
                .checkInLat(attendanceRecord.getCheckInLat())
                .checkInLon(attendanceRecord.getCheckInLon())
                .checkInTime(attendanceRecord.getCheckInTime())
                .build())
            .build();
    }

    public PagedResponse<StudentRecordResponse> getHistoryAttendance(Pageable pageable, User user, UUID scheduleId) {
        var attendanceRecords = attendanceRecordRepository.findAllByScheduleId(scheduleId, user, pageable);

        var content = attendanceRecords.stream()
            .map(record -> StudentRecordResponse.builder()
                .sessionId(record.getId())
                .scheduleId(record.getAttendanceSession().getSchedule().getId())
                .scheduleId(record.getAttendanceSession().getSchedule().getId())
                .courseClassName(record.getAttendanceSession().getSchedule().getCourseClass().getName())
                .courseName(record.getAttendanceSession().getSchedule().getCourseClass().getCourse().getName())
                .openedAt(record.getAttendanceSession().getOpenedAt())
                .closedAt(record.getAttendanceSession().getClosedAt())
                .attendanceStatus(record.getAttendanceStatus())
                .lecturerName(record.getAttendanceSession().getSchedule().getCourseClass().getLecturer().getFullName())
                .build()
            ).toList();

        return PagedResponse.<StudentRecordResponse>builder()
            .content(content)
            .size(pageable.getPageSize())
            .totalElements(attendanceRecords.getTotalElements())
            .last(attendanceRecords.isLast())
            .page(pageable.getPageNumber())
            .totalPages(attendanceRecords.getTotalPages())
            .build();
    }

    public PagedResponse<AttendanceSummaryResponse> getAttendanceSummary(User user) {
        var student = userRepository.findById(user.getId())
            .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_FOUND));

        var enrollments = enrollmentRepository.findByStudentId(user.getId());

        var content = enrollments.stream().map(enrollment -> {
            var courseClass = enrollment.getCourseClass();
            var session = attendanceSessionRepository.findByCourseClassIds(List.of(courseClass.getId()));

            var totalMeetings = session.size();

            long present = 0;
            long late = 0;
            long absent = 0;
            long permitted = 0;
            double percentage = 0.0;

            if(totalMeetings > 0) {
                var sessionIds = session.stream().map(AttendanceSession::getId).toList();

                var records = attendanceRecordRepository.findBySessionsIdAndUserId(sessionIds, student.getId());

                present = records.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.PRESENT).count();
                absent = records.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.ABSENT).count();
                late = records.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.LATE).count();
                permitted = records.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.PERMITTED).count();

                double totalAttended = present + late + permitted;
                percentage = (totalAttended / totalMeetings) * 100.0;
            }

            return AttendanceSummaryResponse.builder()
                .courseClassId(courseClass.getId())
                .courseClassName(courseClass.getName())
                .courseName(courseClass.getCourse().getName())
                .lecturerName(courseClass.getLecturer().getFullName())
                .totalMeetings(totalMeetings)
                .attendancePercentage(Math.round(percentage * 100.0) / 100.0)
                .totalAbsent(absent)
                .totalLate(late)
                .totalPresent(present)
                .totalPermitted(permitted)
                .build();
        }).toList();

        return PagedResponse.<AttendanceSummaryResponse>builder()
            .content(content)
            .size(content.size() > 0 ? content.size() : 10)
            .totalElements(content.size())
            .last(true)
            .totalPages(1)
            .page(0)
            .build();
    }

    public PagedResponse<StudentScheduleResponse> getStudentSchedule(Pageable pageable, User user) {
        var studentSchedule = scheduleRepository.findByUsers(user, pageable);

        var content = studentSchedule.stream()
            .map(schedule -> StudentScheduleResponse.builder()
                .courseId(schedule.getCourseClass().getCourse().getId())
                .courseClassId(schedule.getCourseClass().getId())
                .scheduleId(schedule.getId())
                .courseCode(schedule.getCourseClass().getCourse().getCourseCode())
                .courseName(schedule.getCourseClass().getCourse().getName())
                .credits(schedule.getCourseClass().getCourse().getCredits())
                .courseClassName(schedule.getCourseClass().getName())
                .lecturerName(schedule.getCourseClass().getLecturer().getFullName())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .classroomName(schedule.getClassroomName())
                .build()
            ).toList();

        return PagedResponse.<StudentScheduleResponse>builder()
            .content(content)
            .page(pageable.getPageNumber())
            .size(pageable.getPageSize())
            .totalElements(studentSchedule.getTotalElements())
            .last(studentSchedule.isLast())
            .totalPages(studentSchedule.getTotalPages())
            .build();
    }
}
