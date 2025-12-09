package com.absensi.simkuliahbackend.controller.student;

import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.model.request.AttendanceRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.AttendanceResponse;
import com.absensi.simkuliahbackend.model.response.AttendanceSummaryResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.model.response.StudentRecordResponse;
import com.absensi.simkuliahbackend.model.response.StudentScheduleResponse;
import com.absensi.simkuliahbackend.model.response.StudentSessionResponse;
import com.absensi.simkuliahbackend.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
@PreAuthorize("hasAnyRole('STUDENT')")
public class StudentController {

    private final StudentService studentService;

    @GetMapping(
        path = "/schedules/today",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PagedResponse<StudentSessionResponse>> getAttendance(
        @PageableDefault(sort = "openedAt", direction = Sort.Direction.ASC) Pageable pageable,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(studentService.getAttendanceToday(pageable, user));
    }

    @PostMapping(
        path = "/student/attendance"
    )
    public ResponseEntity<ApiResponse<AttendanceResponse>> attendance(
        @RequestBody @Valid AttendanceRequest request,
        @AuthenticationPrincipal User user
        ) {
        return ResponseEntity.ok(studentService.attendance(request, user));
    }

    // TODO cari penyebab kenapa saat di hit res.status 200 tapi tidak ada data

    @GetMapping(
        path = "/student/attendances/history"
    )
    public ResponseEntity<PagedResponse<StudentRecordResponse>> getHistoryAttendance(
        @PageableDefault(sort = "checkInTime", direction = Sort.Direction.DESC) Pageable pageable,
        @AuthenticationPrincipal User user,
        @RequestParam(name = "scheduleId")UUID scheduleId
        ) {
        return ResponseEntity.ok(studentService.getHistoryAttendance(pageable, user, scheduleId));
    }

    @GetMapping(
        path = "/student/attendances/summary"
    )
    public ResponseEntity<PagedResponse<AttendanceSummaryResponse>> getAttedanceSummary(
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(studentService.getAttendanceSummary(user));
    }

    @GetMapping(
        path = "/student/schedules"
    )
    public ResponseEntity<PagedResponse<StudentScheduleResponse>> getStudentSchedule(
        @PageableDefault(sort = "dayOfWeek", direction = Sort.Direction.ASC) Pageable pageable,
        @AuthenticationPrincipal User user
    ){
        return ResponseEntity.ok(studentService.getStudentSchedule(pageable, user));
    }
}
