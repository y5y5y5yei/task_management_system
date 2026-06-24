package com.taskmgmt.controller;

import com.taskmgmt.dto.ApiResponse;
import com.taskmgmt.dto.DashboardResponse;
import com.taskmgmt.service.DashboardService;
import com.taskmgmt.util.CurrentUserUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final CurrentUserUtil currentUserUtil;

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard() {
        Long userId = currentUserUtil.getCurrentUserId();
        String role = currentUserUtil.getCurrentRole();
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getDashboard(userId, role)));
    }
}
