package com.absensi.simkuliahbackend.controller.management;

import com.absensi.simkuliahbackend.model.request.CreateCourseClassRequest;
import com.absensi.simkuliahbackend.model.request.UpdateCourseClassRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.ManagementCourseClassResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.service.CourseClassService;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/course-class")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN')")
public class ManagementCourseClassController {

    private final CourseClassService courseClassService;

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<ManagementCourseClassResponse>> createCourseClass(
        @RequestBody @Valid CreateCourseClassRequest request
    ){
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(courseClassService.createCourseClass(request));
    }

    @GetMapping(
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PagedResponse<ManagementCourseClassResponse>> getAllCourseClass(
        @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
            return ResponseEntity.ok(courseClassService.getAllCourseClass(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ManagementCourseClassResponse>> getCourseClassById(@PathVariable UUID id) {
        return ResponseEntity.ok(courseClassService.getCourseClassById(id));
    }

    @PutMapping(
        path = "/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<ManagementCourseClassResponse>> updateCourseClass(
        @RequestBody @Valid UpdateCourseClassRequest request, @PathVariable UUID id
    ){
        return ResponseEntity.ok(courseClassService.updateCourseClass(request, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourseClass(@PathVariable UUID id){
        courseClassService.deleteCourseClassId(id);
        return ResponseEntity.noContent().build();
    }
}
