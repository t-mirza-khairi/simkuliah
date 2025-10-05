package com.absensi.simkuliahbackend.controller.management;

import com.absensi.simkuliahbackend.model.request.ManagementUserRequest;
import com.absensi.simkuliahbackend.model.request.UpdateUserRequest;
import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.ManagementUserResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.service.ManagementUserService;
import jakarta.mail.MessagingException;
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

import java.io.UnsupportedEncodingException;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/user")
@PreAuthorize("hasAnyRole('ADMIN')")
public class ManagementUserController {

    private final ManagementUserService managementUserService;

    @PostMapping(
        produces = MediaType.APPLICATION_JSON_VALUE,
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<ManagementUserResponse>> createUser(@RequestBody @Valid ManagementUserRequest request) throws MessagingException, UnsupportedEncodingException {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(managementUserService.createUser(request));
    }

    @GetMapping(
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PagedResponse<ManagementUserResponse>> getAllUsers(
        @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ){
        return ResponseEntity.ok(managementUserService.getAllUsers(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ManagementUserResponse>> getUserById(@PathVariable UUID id){
        return ResponseEntity.ok(managementUserService.getUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ManagementUserResponse>> updateUser(
        @RequestBody @Valid UpdateUserRequest request,
        @PathVariable UUID id
    ){
        return ResponseEntity.ok(managementUserService.updateUser(request, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable UUID id){
        return ResponseEntity.ok(managementUserService.deleteUser(id));
    }
}

