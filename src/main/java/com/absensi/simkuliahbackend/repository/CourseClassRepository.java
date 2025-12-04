package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.CourseClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CourseClassRepository extends JpaRepository<CourseClass, UUID> {
    List<CourseClass> findByIdIn(List<UUID> courseClasses);
}
