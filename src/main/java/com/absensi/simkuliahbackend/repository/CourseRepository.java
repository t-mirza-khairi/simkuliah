package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {
}
