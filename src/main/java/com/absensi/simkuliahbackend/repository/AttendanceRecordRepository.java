package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, UUID> {
}
