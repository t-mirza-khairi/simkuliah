package com.absensi.simkuliahbackend.controller.management;

import com.absensi.simkuliahbackend.model.request.CreateCourseRequest;
import com.absensi.simkuliahbackend.model.request.UpdateCourseRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.ManagementCourseResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.service.CourseManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.print.attribute.standard.Media;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/management/course")
@PreAuthorize("hasAnyRole('ADMIN')")
public class CourseManagementController {

    private final CourseManagementService courseManagementService;

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<ManagementCourseResponse>> createCourse(
        @RequestBody @Valid CreateCourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(courseManagementService.createCourse(request));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<ManagementCourseResponse>> getAllCourses(
        @PageableDefault(sort = "courseCode", direction = Sort.Direction.ASC)
        Pageable pageable
    ) {
        return ResponseEntity.ok(courseManagementService.getAllCourse(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ManagementCourseResponse>> getCourseById(@PathVariable UUID id) {
        return ResponseEntity.ok(courseManagementService.getCourseById(id));
    }

    @PutMapping(
        path = "/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<ManagementCourseResponse>> updateCourse(
        @RequestBody @Valid UpdateCourseRequest request, @PathVariable UUID id
    ){
      return ResponseEntity.ok(courseManagementService.updateCourse(request, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable UUID id) {
        courseManagementService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}
