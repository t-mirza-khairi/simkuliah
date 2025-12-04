package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.Course;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {
    boolean existsByCourseCode(String courseCode);

    Page<Course> findByDeletedAtIsNull(Pageable pageable);

    Optional<Course> findByIdAndDeletedAtIsNull(UUID id);

    @Modifying
    @Query("UPDATE Course c SET c.deletedAt = CURRENT TIMESTAMP WHERE c.id = :id")
    void softDelete(@Param("id") UUID id);

    boolean existsByIdAndDeletedAtNotNull(UUID id);

    long countByDeletedAtIsNull();
}
