package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.CourseClass;
import com.absensi.simkuliahbackend.model.entity.Enrollment;
import com.absensi.simkuliahbackend.model.entity.Schedule;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ScheduleRepository extends JpaRepository<Schedule, UUID> {
    boolean existsByDayOfWeekAndStartTimeAndEndTimeAndCourseClass(DayOfWeek dayOfWeek, LocalDateTime localDateTime, LocalDateTime localDateTime1, CourseClass courseClass);

    @Query("""
            SELECT COUNT(s) > 0 FROM Schedule s WHERE s.dayOfWeek = :dayOfWeek
            AND s.startTime < :endTime AND s.endTime > :startTime
            AND s.classroomLocationLat = :lat AND s.classroomLocationLon = :lon
        """)
    boolean existsScheduleConflict(
        @Param("dayOfWeek") DayOfWeek dayOfWeek,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("lat") double lat,
        @Param("lon") double lon
    );

    @Query("SELECT DISTINCT s FROM Schedule s WHERE s.dayOfWeek = :dayOfWeek AND s.courseClass IN :courseClasses")
    Page<Schedule> findDistinctByDayOfWeekAndCourseClassIn(
        @Param("dayOfWeek") DayOfWeek dayOfWeek,
        @Param("courseClasses") Collection<CourseClass> courseClasses,
        Pageable pageable
    );

    List<Schedule> findByDayOfWeek(DayOfWeek currentDayOfWeek);
}
