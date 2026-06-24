package com.taskmgmt.controller;

import com.taskmgmt.dto.*;
import com.taskmgmt.entity.User;
import com.taskmgmt.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(ApiResponse.success("注册成功", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("登录成功", response));
    }

    @GetMapping("/mentors")
    public ResponseEntity<ApiResponse<List<User>>> getMentors() {
        return ResponseEntity.ok(ApiResponse.success(authService.getMentors()));
    }

    @GetMapping("/interns")
    public ResponseEntity<ApiResponse<List<User>>> getAllInterns() {
        return ResponseEntity.ok(ApiResponse.success(authService.getAllInterns()));
    }

    @GetMapping("/interns/mentor/{mentorId}")
    public ResponseEntity<ApiResponse<List<User>>> getInternsByMentor(@PathVariable Long mentorId) {
        return ResponseEntity.ok(ApiResponse.success(authService.getInternsByMentor(mentorId)));
    }
}
