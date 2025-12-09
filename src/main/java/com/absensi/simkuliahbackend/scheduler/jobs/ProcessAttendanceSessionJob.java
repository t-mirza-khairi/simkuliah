package com.absensi.simkuliahbackend.scheduler.jobs;

import com.absensi.simkuliahbackend.model.entity.AttendanceRecord;
import com.absensi.simkuliahbackend.model.entity.AttendanceSession;
import com.absensi.simkuliahbackend.model.enums.AttendanceStatus;
import com.absensi.simkuliahbackend.model.enums.SessionStatus;
import com.absensi.simkuliahbackend.repository.AttendanceRecordRepository;
import com.absensi.simkuliahbackend.repository.AttendanceSessionRepository;
import com.absensi.simkuliahbackend.repository.EnrollmentRepository;
import com.absensi.simkuliahbackend.repository.ScheduleRepository;
import com.absensi.simkuliahbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProcessAttendanceSessionJob implements Job {

    private final ScheduleRepository scheduleRepository;
    private final AttendanceSessionRepository attendanceSessionRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;

    private static final long OPEN_WINDOW_MINUTES = 5;

    @Override
    @Transactional
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info("Executing ProccessAttendanceSessionJob at {}", LocalDateTime.now());

        var today = LocalDate.now();
        var now = LocalDateTime.now();
        var currentDayOfWeek = today.getDayOfWeek();

        try {
            openNewSessions(today, now, currentDayOfWeek);
        } catch (Exception e) {
            log.error("Failed opening attendance sessions: {}", e.getMessage(), e);
            log.error("!!! Exception during openNewSessions: {}", e.getMessage(), e);
        }

        try {
            openPendingSessions(today, now);
        } catch (Exception e){
            log.error("Failed activating pending sessions: {}", e.getMessage(), e);
        }

        try {
            closeExpiredSessions(today, now);
        } catch (Exception e) {
            log.error("Error closing attendance sessions: {}", e.getMessage(), e);
            log.error("!!! Exception during closeExpiredSessions: {}", e.getMessage(), e); // Tambahkan 'e' di akhir
        }
        log.info("Finished ProccessAttendanceSessionJob exception at {}", currentDayOfWeek);
    }

    private void openNewSessions(LocalDate today, LocalDateTime now, DayOfWeek currentDayOfWeek) {
        log.debug("Checking schedules for opening sessions on {}", currentDayOfWeek);
        var todaySchedules = scheduleRepository.findByDayOfWeek(currentDayOfWeek);

        todaySchedules.stream()
            .forEach(schedule -> {
                var scheduleTime = schedule.getStartTime();

                var startTime = scheduleTime.atDate(today);
                var openTimeThreshold = startTime.minus(OPEN_WINDOW_MINUTES, ChronoUnit.MINUTES);

                if (!now.isBefore(openTimeThreshold) && now.isBefore(startTime)) {
                    log.debug("Current time {} is within open window for schedule ID {}", now, schedule.getId());

                    var sessionExists = attendanceSessionRepository.existsByScheduleIdAndSessionDate(schedule.getId(), today);

                    if (!sessionExists) {
                        log.info("Creating new OPEN session for schedule ID {} on {}", schedule.getId(), today);
                        var newSession = AttendanceSession.builder()
                            .schedule(schedule)
                            .sessionDate(today)
                            .status(SessionStatus.OPEN)
                            .openedAt(startTime)
                            .closedAt(schedule.getEndTime().atDate(today))
                            .build();
                        attendanceSessionRepository.save(newSession);
                        log.info("Successfully created session ID {}", newSession.getId());
                    } else {
                        log.debug("Session already exists for schedule ID {} on {}", schedule.getId(), today);
                    }
                    log.trace("Current time {} is outside open window ({} - {}) for schedule ID {}", now, openTimeThreshold, startTime, schedule.getId());
                }
            });
    }

    private void openPendingSessions(LocalDate today, LocalDateTime now){
        log.debug("Checking for PENDING (CLOSE) sessions to open at {}", now);

        var closedSessions = attendanceSessionRepository.findByStatus(SessionStatus.CLOSE);

        closedSessions.stream()
            .filter(session -> {
                var isToday = session.getSessionDate().equals(today);
                var isTimeDesignated = now.isAfter(session.getOpenedAt()) || now.isEqual(session.getOpenedAt());
                var isNotExpired = now.isBefore(session.getClosedAt());
                return isToday && isTimeDesignated && isNotExpired;
            })
            .forEach(session -> {
                log.info("Activating pending session ID {}. Time is within range ({} - {})",
                    session.getId(), session.getOpenedAt(), session.getClosedAt());

                session.setStatus(SessionStatus.OPEN);
                attendanceSessionRepository.save(session);
            });
    }

    private void closeExpiredSessions(LocalDate today, LocalDateTime now) {
        log.debug("Checking for OPEN sessions to close at {}", now);
        var openSessions = attendanceSessionRepository.findByStatus(SessionStatus.OPEN);

        openSessions.stream()
            .filter(session -> {
                var endTime = session.getSchedule().getEndTime().atDate(today);
                return now.isAfter(endTime) && !session.getSessionDate().isAfter(today);
            })
            .forEach(session -> {
                log.info("Closing session ID {} as current time {} is after end time {}",
                    session.getId(), now, session.getSchedule().getId(), session.getSchedule().getEndTime().atDate(today));

                session.setStatus(SessionStatus.CLOSE);
                var closedSession = attendanceSessionRepository.save(session);
                log.info("Session ID {} status updated to CLOSED", closedSession.getId());
                markAbsentStudents(closedSession);
            });
    }

    private void markAbsentStudents(AttendanceSession closedSession) {
        var sessionId = closedSession.getId();
        var courseClassId = closedSession.getSchedule().getCourseClass().getId();

        Set<UUID> enrolledStudentIds = enrollmentRepository.findByCourseClassId(courseClassId)
            .stream()
            .map(enrollment -> enrollment.getStudent().getId())
            .collect(Collectors.toSet());

        Set<UUID> attendedStudentIds = attendanceRecordRepository.findByAttendanceSessionId(sessionId)
            .stream() // ✨ Gunakan stream
            .map(record -> record.getUser().getId())
            .collect(Collectors.toSet());
        log.debug("Found {} attendance records for session ID {}", attendedStudentIds.size(), sessionId);

        Set<UUID> absentStudentIds = enrolledStudentIds.stream()
            .filter(studentId -> !attendedStudentIds.contains(studentId))
            .collect(Collectors.toSet());

        if (!absentStudentIds.isEmpty()) {
            var absentStudents = userRepository.findAllById(absentStudentIds);

            var absentRecords = absentStudents.stream()
                .map(student -> AttendanceRecord.builder()
                        .attendanceSession(closedSession)
                        .user(student)
                        .attendanceStatus(AttendanceStatus.ABSENT)
                        .checkInTime(null)
                        .checkInLon(0)
                        .checkInLat(0)
                        .build()
                )
                .collect(Collectors.toList());

            attendanceRecordRepository.saveAll(absentRecords);
            log.info("Created {} ABSENT records for session ID {}", absentRecords.size(), sessionId);
        } else {
            log.info("No students to mark as absent for session ID {}", sessionId);
        }
    }
}
