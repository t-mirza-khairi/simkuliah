package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.AttendanceRecord;
import com.absensi.simkuliahbackend.model.entity.AttendanceSession;
import com.absensi.simkuliahbackend.model.entity.User;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, UUID> {

    boolean existsByAttendanceSessionAndUser(AttendanceSession session, User user);

    Page<AttendanceRecord> findAllByAttendanceSessionId(UUID sessionId, Pageable pageable);

    List<AttendanceRecord> findByAttendanceSessionId(UUID sessionId);

    @Query("SELECT COUNT(r) > 0 FROM AttendanceRecord r WHERE r.id = :recordId AND r.user.id = :lecturerId")
    boolean isRecordOwnedByLecturer(
        @Param("recordId") UUID recordId,
        @Param("lecturerId") UUID lecturerId
    );

    @Query(
        """
        SELECT a FROM AttendanceRecord a WHERE 
            a.attendanceSession.schedule.id = :scheduleId AND 
            a.user = :user
    """
    )
    Page<AttendanceRecord> findAllByScheduleId(
        @Param("scheduleId") UUID scheduleId,
        @Param("user") User user,
        Pageable pageable
    );

    @Query("SELECT r FROM AttendanceRecord r WHERE r.attendanceSession.id IN :sessionIds")
    List<AttendanceRecord> findByAttendanceSessionIdIn(@Param("sessionIds") List<UUID> sessionIds);

    @Query("""
    SELECT r FROM AttendanceRecord r 
    WHERE r.attendanceSession.id IN :sessionIds
    AND r.user.id = :userId
""")
    List<AttendanceRecord> findBySessionsIdAndUserId(
        @Param("sessionIds") List<UUID> sessionIds,
        @Param("userId") UUID userId
    );
}
