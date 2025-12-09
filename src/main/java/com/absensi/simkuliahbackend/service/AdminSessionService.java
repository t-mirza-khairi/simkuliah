package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.AttendanceSession;
import com.absensi.simkuliahbackend.model.enums.SessionStatus;
import com.absensi.simkuliahbackend.model.request.AdminSessionRequest;
import com.absensi.simkuliahbackend.model.request.UpdateSessionRequest;
import com.absensi.simkuliahbackend.model.response.AdminSessionResponse;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.repository.AttendanceSessionRepository;
import com.absensi.simkuliahbackend.repository.ScheduleRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class AdminSessionService {

    private final AttendanceSessionRepository attendanceSessionRepository;
    private final ScheduleRepository scheduleRepository;

    @Transactional
    public ApiResponse<AdminSessionResponse> createSession(AdminSessionRequest request) {
        var schedule = scheduleRepository.findById(request.scheduleId())
            .orElseThrow(() -> new ApiException(ErrorCode.SCHEDULE_NOT_FOUND));

        if (attendanceSessionRepository.existsByScheduleIdAndSessionDate(request.scheduleId(), request.sessionDate())) {
            throw new ApiException(ErrorCode.SESSION_ALREADY_EXISTS);
        }

        var status = LocalDateTime.now().isBefore(request.openedAt()) ? SessionStatus.CLOSE : SessionStatus.OPEN;

        var session = AttendanceSession.builder()
            .schedule(schedule)
            .sessionDate(request.sessionDate())
            .openedAt(request.openedAt())
            .closedAt(request.closedAt())
            .status(status)
            .build();

        attendanceSessionRepository.save(session);

        return ApiResponse.<AdminSessionResponse>builder()
            .message("Success create new session")
            .data(AdminSessionResponse.builder()
                .id(session.getId())
                .scheduleId(session.getSchedule().getId())
                .status(session.getStatus())
                .openedAt(session.getOpenedAt())
                .closedAt(session.getClosedAt())
                .sessionDate(session.getSessionDate())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build())
            .build();
    }

    public PagedResponse<AdminSessionResponse> getAllSessions(Pageable pageable) {
        var sessions = attendanceSessionRepository.findAll(pageable);

        var content = sessions.stream()
            .map(session -> AdminSessionResponse.builder()
                .id(session.getId())
                .scheduleId(session.getSchedule().getId())
                .courseName(session.getSchedule().getCourseClass().getCourse().getName())
                .status(session.getStatus())
                .sessionDate(session.getSessionDate())
                .openedAt(session.getOpenedAt())
                .closedAt(session.getClosedAt())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build()
            ).toList();

        return PagedResponse.<AdminSessionResponse>builder()
            .content(content)
            .page(pageable.getPageNumber())
            .totalPages(sessions.getTotalPages())
            .totalElements(sessions.getTotalElements())
            .size(pageable.getPageSize())
            .last(sessions.isLast())
            .build();
    }

    public ApiResponse<AdminSessionResponse> getSessionById(UUID id) {
        var session = attendanceSessionRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.SESSION_NOT_FOUND));

        return ApiResponse.<AdminSessionResponse>builder()
            .message("Success get session")
            .data(AdminSessionResponse.builder()
                .id(session.getId())
                .scheduleId(session.getSchedule().getId())
                .courseName(session.getSchedule().getCourseClass().getCourse().getName())
                .status(session.getStatus())
                .sessionDate(session.getSessionDate())
                .openedAt(session.getOpenedAt())
                .closedAt(session.getClosedAt())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build())
            .build();
    }

    @Transactional
    public void deleteSession(UUID id) {
        var session = attendanceSessionRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.SESSION_NOT_FOUND));

        attendanceSessionRepository.delete(session);
    }

    @Transactional
    public ApiResponse<AdminSessionResponse> updateSession(UpdateSessionRequest request, UUID id) {
        var session = attendanceSessionRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.SESSION_NOT_FOUND));

        var schedule = scheduleRepository.findById(request.scheduleId())
                .orElseThrow(() -> new ApiException(ErrorCode.SCHEDULE_NOT_FOUND));

        session.setSessionDate(request.sessionDate());
        session.setOpenedAt(request.openedAt());
        session.setClosedAt(request.closedAt());
        session.setSchedule(schedule);

        attendanceSessionRepository.save(session);

        return ApiResponse.<AdminSessionResponse>builder()
            .message("Success update session")
            .data(AdminSessionResponse.builder()
                .id(session.getId())
                .openedAt(session.getOpenedAt())
                .closedAt(session.getClosedAt())
                .sessionDate(session.getSessionDate())
                .scheduleId(session.getSchedule().getId())
                .courseName(session.getSchedule().getCourseClass().getName())
                .build())
            .build();
    }

    private void updateIfPresent(String value, Consumer<String> setter) {
        if(value != null && !value.trim().isEmpty()) {
            setter.accept(value);
        }
    }

    private <T> void updateIfNotNull(T value,  Consumer<T> setter) {
        Optional.ofNullable(value).ifPresent(setter);
    }

}
