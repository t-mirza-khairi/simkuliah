package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.entity.Course;
import com.absensi.simkuliahbackend.model.request.CreateCourseRequest;
import com.absensi.simkuliahbackend.model.request.UpdateCourseRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.ManagementCourseResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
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
public class CourseManagementService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Transactional
    public ApiResponse<ManagementCourseResponse> createCourse(CreateCourseRequest request) {
        if (courseRepository.existsByCourseCode(request.courseCode())) {
            throw new ApiException(ErrorCode.COURSE_ALREADY_EXISTS);
        }

        var course = Course.builder()
            .courseCode(request.courseCode())
            .name(request.name())
            .credits(request.credits())
            .description(request.description())
            .build();
        courseRepository.save(course);

        return ApiResponse.<ManagementCourseResponse>builder()
            .message("Course created successfully")
            .data(ManagementCourseResponse.builder()
                .id(course.getId())
                .courseCode(course.getCourseCode())
                .description(course.getDescription())
                .credits(course.getCredits())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build())
            .build();
    }

    public PagedResponse<ManagementCourseResponse> getAllCourse(Pageable pageable) {
        var courses = courseRepository.findByDeletedAtIsNull(pageable);

        var content = courses.stream()
            .map(course -> ManagementCourseResponse.builder()
                .id(course.getId())
                .courseCode(course.getCourseCode())
                .name(course.getName())
                .description(course.getCourseCode())
                .credits(course.getCredits())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build())
            .toList();

        return PagedResponse.<ManagementCourseResponse>builder()
            .content(content)
            .size(pageable.getPageSize())
            .totalElements(courses.getTotalElements())
            .last(courses.isLast())
            .page(pageable.getPageNumber())
            .totalPages(courses.getTotalPages())
            .build();
    }

    public ApiResponse<ManagementCourseResponse> getCourseById(UUID id) {
        var course = courseRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new ApiException(ErrorCode.COURSE_NOT_FOUND));

        return ApiResponse.<ManagementCourseResponse>builder()
            .message("Success get course")
            .data(ManagementCourseResponse.builder()
                .id(course.getId())
                .name(course.getName())
                .courseCode(course.getCourseCode())
                .credits(course.getCredits())
                .description(course.getDescription())
                .updatedAt(course.getUpdatedAt())
                .createdAt(course.getCreatedAt())
                .build())
            .build();
    }

    @Transactional
    public ApiResponse<ManagementCourseResponse> updateCourse(UpdateCourseRequest request, UUID id) {
        var course = courseRepository.findById(id)
            .orElseThrow(() -> new ApiException(ErrorCode.COURSE_NOT_FOUND));

        if (courseRepository.existsByIdAndDeletedAtNotNull(id)){
            course.setDeletedAt(null);
        }

        updateIfPresent(request.courseName(), course::setName);
        updateIfNotNull(request.credits(), course::setCredits);
        updateIfPresent(request.description(), course::setDescription);

        var savedCourse = courseRepository.save(course);

        return ApiResponse.<ManagementCourseResponse>builder()
            .message("Course updated successfully")
            .data(ManagementCourseResponse.builder()
                .id(savedCourse.getId())
                .courseCode(savedCourse.getCourseCode())
                .name(savedCourse.getName())
                .credits(savedCourse.getCredits())
                .description(savedCourse.getDescription())
                .createdAt(savedCourse.getCreatedAt())
                .updatedAt(savedCourse.getUpdatedAt())
                .build())
            .build();
    }

    @Transactional
    public void deleteCourse(UUID id) {
        var course = courseRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new ApiException(ErrorCode.COURSE_NOT_FOUND));

        courseRepository.softDelete(course.getId());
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
