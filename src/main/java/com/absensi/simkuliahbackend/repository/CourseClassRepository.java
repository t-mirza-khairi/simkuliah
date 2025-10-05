package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.CourseClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.UUID;

public interface CourseClassRepository extends JpaRepository<CourseClass, UUID> {
}
