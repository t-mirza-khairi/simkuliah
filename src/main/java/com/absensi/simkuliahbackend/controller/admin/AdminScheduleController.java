package com.absensi.simkuliahbackend.controller.admin;

import com.absensi.simkuliahbackend.model.request.CreateScheduleRequest;
import com.absensi.simkuliahbackend.model.request.UpdateScheduleRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.ManagementScheduleResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.service.ManagementScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/schedule")
public class AdminScheduleController {

    private final ManagementScheduleService managementScheduleService;

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<ManagementScheduleResponse>> createSchedule(
        @RequestBody @Valid CreateScheduleRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(managementScheduleService.createSchedule(request));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<ManagementScheduleResponse>> getAllSchedules(
        @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(managementScheduleService.getAllSchedules(pageable));
    }

    @GetMapping(
        path = "/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<ManagementScheduleResponse>> getScheduleById(
        @PathVariable UUID id
    ) {
        return ResponseEntity.ok(managementScheduleService.getScheduleById(id));
    }

    @PutMapping(
        path = "/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<ManagementScheduleResponse>> updateSchedule(
        @PathVariable UUID id,
        @RequestBody @Valid UpdateScheduleRequest request
    ){
        return ResponseEntity.ok(managementScheduleService.updateSchedule(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable UUID id) {
        managementScheduleService.deleteSchedule(id);
        return ResponseEntity.noContent().build();
    }
}
