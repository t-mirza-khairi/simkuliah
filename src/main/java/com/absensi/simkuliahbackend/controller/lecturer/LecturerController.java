package com.absensi.simkuliahbackend.controller.lecturer;

import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.request.UpdateAttendanceStatusRequest;
import com.absensi.simkuliahbackend.model.request.updateLateToleranceRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.LecturerCourseClassResponse;
import com.absensi.simkuliahbackend.model.response.LecturerResponse;
import com.absensi.simkuliahbackend.model.response.LecturerScheduleSummaryResponse;
import com.absensi.simkuliahbackend.model.response.LecturerSessionResponse;
import com.absensi.simkuliahbackend.model.response.ManagementScheduleResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.service.LecturerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/lecturer")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('LECTURER')")
public class LecturerController {

    private final LecturerService lecturerService;

    @GetMapping(
        path = "/attendance-sessions/{sessionId}/records",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PagedResponse<LecturerResponse>> getAttendanceBySession(
        @PageableDefault(sort = "checkInTime", direction = Sort.Direction.DESC) Pageable pageable,
        @PathVariable("sessionId") UUID sessionId,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(lecturerService.getAttendanceBySession(pageable, sessionId, user));
    }

    @GetMapping(
        path = "/sessions/{courseClassId}"
    )
    public ResponseEntity<PagedResponse<LecturerSessionResponse>> getAllSessions(
        @PathVariable UUID courseClassId,
        @PageableDefault(sort = "sessionDate", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(lecturerService.getAllSessions(courseClassId, pageable));
    }

    @PutMapping(
        path = "/attendance-records/{recordId}/status",
        produces = MediaType.APPLICATION_JSON_VALUE,
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<LecturerResponse> updateAttendanceStatus(
        @PathVariable("recordId") UUID recordId,
        @RequestBody UpdateAttendanceStatusRequest request,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(lecturerService.updateAttendanceStatus(recordId, request, user));
    }

    @GetMapping(
        path = "/schedules/{scheduleId}/summary",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<LecturerScheduleSummaryResponse> getScheduleSummary(
        @PathVariable("scheduleId") UUID scheduleId,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(lecturerService.getScheduleSummary(scheduleId, user));
    }

    @PutMapping(
        path = "/schedules/{scheduleId}/policy",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<ManagementScheduleResponse>> updateLateTolerance(
        @PathVariable("scheduleId") UUID scheduleId,
        @RequestBody updateLateToleranceRequest request,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(lecturerService.updateLateTolerance(scheduleId, request, user));
    }

    @GetMapping(
        path = "/course-class"
    )
    public ResponseEntity<PagedResponse<LecturerCourseClassResponse>> getCourseClassByLecturer(
        @PageableDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(lecturerService.getCourseClassByLecturer(pageable, user));
    }
}
