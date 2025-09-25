package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {
}
