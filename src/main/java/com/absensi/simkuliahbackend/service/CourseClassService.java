package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.CourseClass;
import com.absensi.simkuliahbackend.model.request.CreateCourseClassRequest;
import com.absensi.simkuliahbackend.model.request.UpdateCourseClassRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.ManagementCourseClassResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.repository.CourseClassRepository;
import com.absensi.simkuliahbackend.repository.CourseRepository;
import com.absensi.simkuliahbackend.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class CourseClassService {

    private final CourseClassRepository courseClassRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public ApiResponse<ManagementCourseClassResponse> createCourseClass(CreateCourseClassRequest request) {
        var lecturer = userRepository.findByIdAndDeletedAtIsNull(request.lecturerId())
            .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));

        if (!userRepository.existsByIdAndRolesIsLecturer(lecturer.getId())){
            throw new ApiException(ErrorCode.USER_IS_NOT_LECTURER);
        }

        var course = courseRepository.findByIdAndDeletedAtIsNull(request.courseId())
            .orElseThrow(() -> new ApiException(ErrorCode.COURSE_NOT_FOUND));

        var courseClass = CourseClass.builder()
            .course(course)
            .lecturer(lecturer)
            .name(request.name())
            .semester(request.semester())
            .build();

        var savedCourseClass = courseClassRepository.save(courseClass);

        return ApiResponse.<ManagementCourseClassResponse>builder()
            .message("Success create new course class")
            .data(ManagementCourseClassResponse.builder()
                .id(savedCourseClass.getId())
                .lecturerId(savedCourseClass.getLecturer().getId())
                .lecturerName(savedCourseClass.getLecturer().getFullName())
                .courseId(savedCourseClass.getCourse().getId())
                .name(savedCourseClass.getName())
                .semester(savedCourseClass.getSemester())
                .createdAt(savedCourseClass.getCreatedAt())
                .updatedAt(savedCourseClass.getUpdatedAt())
                .build())
            .build();
    }

    public PagedResponse<ManagementCourseClassResponse> getAllCourseClass(Pageable pageable) {
        var courseClasses = courseClassRepository.findAll(pageable);

        var content = courseClasses.stream()
            .map(courseClass -> ManagementCourseClassResponse.builder()
                .id(courseClass.getId())
                .courseId(courseClass.getCourse().getId())
                .lecturerId(courseClass.getLecturer().getId())
                .lecturerName(courseClass.getLecturer().getFullName())
                .name(courseClass.getName())
                .courseName(courseClass.getCourse().getName())
                .semester(courseClass.getSemester())
                .createdAt(courseClass.getCreatedAt())
                .updatedAt(courseClass.getUpdatedAt())
                .build()
            ).toList();

        return PagedResponse.<ManagementCourseClassResponse>builder()
            .content(content)
            .size(pageable.getPageSize())
            .totalElements(courseClasses.getTotalElements())
            .last(courseClasses.isLast())
            .page(pageable.getPageNumber())
            .totalPages(courseClasses.getTotalPages())
            .build();
    }

    public ApiResponse<ManagementCourseClassResponse> getCourseClassById(UUID id) {
        var courseClass = courseClassRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.COURSE_CLASS_NOT_FOUND));

        return ApiResponse.<ManagementCourseClassResponse>builder()
            .message("Success get course class")
            .data(ManagementCourseClassResponse.builder()
                .id(courseClass.getId())
                .courseId(courseClass.getCourse().getId())
                .lecturerId(courseClass.getLecturer().getId())
                .lecturerName(courseClass.getLecturer().getFullName())
                .name(courseClass.getName())
                .semester(courseClass.getSemester())
                .createdAt(courseClass.getCreatedAt())
                .updatedAt(courseClass.getUpdatedAt())
                .build())
            .build();
    }

    @Transactional
    public ApiResponse<ManagementCourseClassResponse> updateCourseClass(UpdateCourseClassRequest request, UUID id) {
        var courseClass = courseClassRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.COURSE_CLASS_NOT_FOUND));

        var lecturer = userRepository.findByIdAndDeletedAtIsNull(request.lecturerId())
                .orElse(null);

        updateIfPresent(request.name(), courseClass::setName);
        updateIfPresent(request.semester(), courseClass::setSemester);
        updateIfNotNull(lecturer, courseClass::setLecturer);

        var savedCourseClass = courseClassRepository.save(courseClass);

        return ApiResponse.<ManagementCourseClassResponse>builder()
            .message("Success update course class")
            .data(ManagementCourseClassResponse.builder()
                .id(savedCourseClass.getId())
                .lecturerId(savedCourseClass.getLecturer().getId())
                .lecturerName(savedCourseClass.getLecturer().getFullName())
                .courseId(savedCourseClass.getCourse().getId())
                .name(savedCourseClass.getName())
                .semester(savedCourseClass.getSemester())
                .createdAt(savedCourseClass.getCreatedAt())
                .updatedAt(savedCourseClass.getUpdatedAt())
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

    @Transactional
    public void deleteCourseClassId(UUID id) {
        var courseClass = courseClassRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.COURSE_CLASS_NOT_FOUND));

        courseClassRepository.delete(courseClass);
    }
}
