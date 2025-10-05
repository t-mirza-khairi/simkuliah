package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.CourseClass;
import com.absensi.simkuliahbackend.model.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.UUID;

public interface ScheduleRepository extends JpaRepository<Schedule, UUID> {

    boolean existsByDayOfWeekAndStartTimeAndEndTimeAndCourseClass(DayOfWeek dayOfWeek, LocalDateTime startTime, LocalDateTime endTime, CourseClass courseClass);

    @Query("""
            SELECT COUNT(s) > 0 FROM Schedule s WHERE s.dayOfWeek = :dayOfWeek
            AND s.startTime < :endTime AND s.endTime > :startTime 
            AND s.classroomLocationLat = :lat AND s.classroomLocationLon = :lon 
        """)
    boolean existsScheduleConflict(
        DayOfWeek dayOfWeek,
        LocalDateTime startTime,
        LocalDateTime endTime,
        double lat,
        double lon
    );
}
