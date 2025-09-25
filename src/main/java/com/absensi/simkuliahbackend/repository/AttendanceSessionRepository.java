package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, UUID> {
}
