package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.AttendanceRecordLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AttendanceRecordLogRepository extends JpaRepository<AttendanceRecordLog, UUID> {
}
