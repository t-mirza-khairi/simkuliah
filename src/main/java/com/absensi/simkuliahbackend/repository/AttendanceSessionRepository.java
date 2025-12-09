package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.AttendanceRecord;
import com.absensi.simkuliahbackend.model.entity.AttendanceSession;
import com.absensi.simkuliahbackend.model.enums.SessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.support.PageableExecutionUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, UUID> {

    boolean existsByScheduleIdAndSessionDate(UUID sessionId, LocalDate sessionDate);

    List<AttendanceSession> findByScheduleId(UUID scheduleId);

    @Query("SELECT r FROM AttendanceRecord r WHERE r.attendanceSession.id IN :sessionIds")
    List<AttendanceRecord> findByAttendanceSessionIdIn(@Param("sessionIds") List<UUID> sessionIds);

    @Query("""
    SELECT s FROM AttendanceSession s WHERE s.schedule.courseClass.id IN :courseClassIds
""")
    List<AttendanceSession> findByCourseClassIds(@Param("courseClassIds") List<UUID> courseClassIds);

    @Query("""
    SELECT s FROM AttendanceSession s
    WHERE s.schedule.courseClass.id IN :courseClassIds AND s.sessionDate = :sessionDate
""")
    Page<AttendanceSession> findCourseClassIdsAndDate(
        @Param("courseClassIds") List<UUID> courseClassIds,
        @Param("sessionDate") LocalDate sessionDate,
        Pageable pageable
    );

    Optional<AttendanceSession> findByIdAndStatus(UUID id, SessionStatus status);


    List<AttendanceSession> findByStatus(SessionStatus sessionStatus);

    Page<AttendanceSession> findBySessionDate(LocalDate now, Pageable pageable);

    @Query("""
        SELECT DISTINCT s 
        FROM AttendanceSession s 
        LEFT JOIN FETCH s.attendanceRecords ar
        JOIN s.schedule sch
        WHERE sch.courseClass.id = :courseClassId
        ORDER BY s.sessionDate DESC, s.openedAt DESC
    """)
    Page<AttendanceSession> findAllSessionsWithRecordsByCourseClassId(@Param("courseClassId") UUID courseClassId, Pageable pageable);
}
