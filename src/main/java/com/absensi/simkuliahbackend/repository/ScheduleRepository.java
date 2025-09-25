package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ScheduleRepository extends JpaRepository<Schedule, UUID> {
}
