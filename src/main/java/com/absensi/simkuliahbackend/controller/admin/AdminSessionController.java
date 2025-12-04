package com.absensi.simkuliahbackend.controller.admin;

import com.absensi.simkuliahbackend.model.request.AdminSessionRequest;
import com.absensi.simkuliahbackend.model.request.UpdateSessionRequest;
import com.absensi.simkuliahbackend.model.response.AdminSessionResponse;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.service.AdminSessionService;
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
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/session")
@PreAuthorize("hasAnyRole('ADMIN')")
public class AdminSessionController {

    private final AdminSessionService adminSessionService;

    @PostMapping(
        produces = MediaType.APPLICATION_JSON_VALUE,
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<AdminSessionResponse>> createSession(
        @RequestBody @Valid AdminSessionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(adminSessionService.createSession(request));
    }

    @GetMapping(
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PagedResponse<AdminSessionResponse>> getAllSessions(
        @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(adminSessionService.getAllSessions(pageable));
    }

    @GetMapping(
        path = "/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<AdminSessionResponse>> getSessionById(
        @PathVariable UUID id
    ) {
        return ResponseEntity.ok(adminSessionService.getSessionById(id));
    }

    @PutMapping(
        path = "/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE,
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<AdminSessionResponse>> updateSession(
        @RequestBody @Valid UpdateSessionRequest request,
        @PathVariable UUID id
    ) {
        return ResponseEntity.ok(adminSessionService.updateSession(request, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable UUID id) {
        adminSessionService.deleteSession(id);
        return ResponseEntity.noContent().build();
    }
}
