package com.absensi.simkuliahbackend.controller.admin;

import com.absensi.simkuliahbackend.model.request.EnrolledStudentResponse;
import com.absensi.simkuliahbackend.model.request.EnrollmentRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.EnrolledCourseClassResponse;
import com.absensi.simkuliahbackend.model.response.EnrollmentResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/enrollments")
@PreAuthorize("hasAnyRole('ADMIN')")
public class AdminEnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/{userId}")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enrollUser(
        @RequestBody @Valid EnrollmentRequest request,
        @PathVariable(name = "userId") UUID userId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(enrollmentService.enrollUser(request, userId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<PagedResponse<EnrolledStudentResponse>> getEnrolledStudents(
        @PathVariable(name = "userId") UUID userId,
        @PageableDefault(sort = "enrollmentDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(enrollmentService.getEnrolledStudents(userId, pageable));
    }

    @GetMapping("/course/{courseClassId}")
    public ResponseEntity<PagedResponse<EnrolledCourseClassResponse>> getEnrolledCourseClass(
            @PathVariable(name = "courseClassId") UUID id,
            @PageableDefault(sort = "enrollmentDate", direction = Sort.Direction.DESC) Pageable pageable
        ){
        return ResponseEntity.ok(enrollmentService.getEnrolledCourseClass(id, pageable));
    }
}
