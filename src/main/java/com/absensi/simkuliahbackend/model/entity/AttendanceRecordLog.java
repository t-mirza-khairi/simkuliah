package com.absensi.simkuliahbackend.model.entity;

import com.absensi.simkuliahbackend.model.enums.AttendanceStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
public class AttendanceRecordLog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private AttendanceStatus oldStatus;

    private AttendanceStatus newStatus;

    private String reason;

    @ManyToOne
    @JoinColumn(name = "changed_by_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "record_id")
    private AttendanceRecord attendanceRecord;
}
