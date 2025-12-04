package com.absensi.simkuliahbackend.controller.admin;

import com.absensi.simkuliahbackend.model.response.ApiResponse;
import com.absensi.simkuliahbackend.model.response.DashboardAdminResponse;
import com.absensi.simkuliahbackend.model.response.DashboardSessionResponse;
import com.absensi.simkuliahbackend.model.response.PagedResponse;
import com.absensi.simkuliahbackend.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/dashboard")
@PreAuthorize("hasAnyRole('ADMIN')")
public class DashboardAdminController {

    private final DashboardService dashboardService;

    @GetMapping(
        path = "/stats",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<DashboardAdminResponse>> getDashboardStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }

    @GetMapping(
        path = "/sessions/today",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PagedResponse<DashboardSessionResponse>> getTodaySession(
        @PageableDefault(sort = "openedAt", direction = Sort.Direction.ASC) Pageable pageable
    ){
        return ResponseEntity.ok(dashboardService.getTodaySessions(pageable));
    }
}
