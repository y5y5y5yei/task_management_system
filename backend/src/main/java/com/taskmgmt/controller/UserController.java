package com.taskmgmt.controller;

import com.taskmgmt.dto.ApiResponse;
import com.taskmgmt.dto.AuthResponse;
import com.taskmgmt.entity.User;
import com.taskmgmt.service.AuthService;
import com.taskmgmt.util.CurrentUserUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;
    private final CurrentUserUtil currentUserUtil;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> getCurrentUser() {
        Long userId = currentUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(authService.getUserById(userId)));
    }

    @GetMapping("/mentors")
    public ResponseEntity<ApiResponse<List<User>>> getMentors() {
        return ResponseEntity.ok(ApiResponse.success(authService.getMentors()));
    }

    @GetMapping("/interns")
    public ResponseEntity<ApiResponse<List<User>>> getAllInterns() {
        return ResponseEntity.ok(ApiResponse.success(authService.getAllInterns()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(authService.getUserById(id)));
    }
}
