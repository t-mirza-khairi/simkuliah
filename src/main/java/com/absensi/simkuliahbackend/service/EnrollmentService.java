package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.Enrollment;
import com.absensi.simkuliahbackend.model.entity.EnrollmentId;
import com.absensi.simkuliahbackend.model.enums.UserRoles;
import com.absensi.simkuliahbackend.model.request.EnrolledStudentResponse;
import com.absensi.simkuliahbackend.model.request.EnrollmentRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.EnrolledCourseClassResponse;
import com.absensi.simkuliahbackend.model.response.EnrollmentResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.repository.CourseClassRepository;
import com.absensi.simkuliahbackend.repository.EnrollmentRepository;
import com.absensi.simkuliahbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final UserRepository userRepository;
    private final CourseClassRepository courseClassRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public ApiResponse<EnrollmentResponse> enrollUser(EnrollmentRequest request, UUID userId) {
        var user = userRepository.findById(userId)
            .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_FOUND));

        var courseToAdd = courseClassRepository.findByIdIn(request.courseClassId());
        var now = LocalDateTime.now();

        var isIdentical = enrollmentRepository.isEnrollmentIdentical(user.getId(), request.courseClassId(), request.courseClassId().size());

        if (isIdentical) {
            throw new ApiException(ErrorCode.USER_ALREADY_ENROLLED);
        }

        if (user.getRoles() != UserRoles.STUDENT) {
            throw new ApiException(ErrorCode.AUTH_USER_NOT_STUDENT);
        }

        var enrollments = courseToAdd.stream()
            .map(courseClass -> {
                var enrollmentId = new EnrollmentId(user.getId(), courseClass.getId());

                return Enrollment.builder()
                    .id(enrollmentId)
                    .student(user)
                    .courseClass(courseClass)
                    .enrollmentDate(now)
                    .build();
            })
            .collect(Collectors.toList());

        enrollmentRepository.saveAll(enrollments);

        return ApiResponse.<EnrollmentResponse>builder()
            .message("Enrollment success")
            .data(EnrollmentResponse.builder()
                .studentId(user.getId())
                .enrollmentDate(now)
                .build()
            )
            .build();
    }

    public PagedResponse<EnrolledStudentResponse> getEnrolledStudents(UUID userId, Pageable pageable) {
        var user = userRepository.findById(userId)
            .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_FOUND));

        var enrollments = enrollmentRepository.findByStudent(user, pageable);

        var content = enrollments.stream()
            .map(enrollment -> EnrolledStudentResponse.builder()
                .studentId(enrollment.getStudent().getId())
                .enrollmentDate(enrollment.getEnrollmentDate())
                .studentIdentifierNumber(enrollment.getStudent().getIdentifierNumber())
                .studentName(enrollment.getStudent().getFullName())
                .courseClassId(enrollment.getCourseClass().getId())
                .courseClassName(enrollment.getCourseClass().getName())
                .courseName(enrollment.getCourseClass().getCourse().getName())
                .build()
            ).toList();

        return PagedResponse.<EnrolledStudentResponse>builder()
            .content(content)
            .size(content.size())
            .totalElements(content.size())
            .last(enrollments.isLast())
            .totalPages(enrollments.getTotalPages())
            .page(enrollments.getNumber())
            .build();
    }

    public PagedResponse<EnrolledCourseClassResponse> getEnrolledCourseClass(UUID id, Pageable pageable) {
        var courseClass = courseClassRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.COURSE_CLASS_NOT_FOUND));

        var enrollments = enrollmentRepository.findByCourseClass(courseClass, pageable);

        var content = enrollments.stream()
            .map(enrollment -> EnrolledCourseClassResponse.builder()
                .courseClassId(enrollment.getCourseClass().getId())
                .courseClassName(enrollment.getCourseClass().getName())
                .courseName(enrollment.getCourseClass().getCourse().getName())
                .studentId(enrollment.getStudent().getId())
                .studentName(enrollment.getStudent().getFullName())
                .identifierNumber(enrollment.getStudent().getIdentifierNumber())
                .lecturerName(enrollment.getCourseClass().getLecturer().getFullName())
                .enrollmentDate(enrollment.getEnrollmentDate())
                .build()
            ).toList();

        return PagedResponse.<EnrolledCourseClassResponse>builder()
            .content(content)
            .size(content.size())
            .totalElements(content.size())
            .last(enrollments.isLast())
            .totalPages(enrollments.getTotalPages())
            .page(enrollments.getNumber())
            .build();
    }
}
