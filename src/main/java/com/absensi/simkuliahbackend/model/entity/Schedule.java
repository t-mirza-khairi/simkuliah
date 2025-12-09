package com.absensi.simkuliahbackend.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name = "schedules", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"course_class_id", "day_of_week", "start_time", "end_time"})
})
public class Schedule extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private String classroomName;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    @Column(nullable = false)
    private double classroomLocationLat;

    @Column(nullable = false)
    private double classroomLocationLon;

    @Column(nullable = false)
    private int locationRadiusMeters;

    @Column(nullable = false)
    private int lateToleranceMinutes;

    @ManyToOne
    @JoinColumn(name = "course_class_id")
    private CourseClass courseClass;


    @OneToMany(mappedBy = "schedule")
    private List<AttendanceSession> attendanceSessions;

}
