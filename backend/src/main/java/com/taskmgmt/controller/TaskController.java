package com.taskmgmt.controller;

import com.taskmgmt.dto.*;
import com.taskmgmt.service.TaskService;
import com.taskmgmt.util.CurrentUserUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final CurrentUserUtil currentUserUtil;

    @PostMapping
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @Valid @RequestBody TaskRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        TaskResponse response = taskService.createTask(request, userId);
        return ResponseEntity.ok(ApiResponse.success("任务创建成功", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        String role = currentUserUtil.getCurrentRole();
        TaskResponse response = taskService.updateTask(id, request, userId, role);
        return ResponseEntity.ok(ApiResponse.success("任务更新成功", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable Long id) {
        Long userId = currentUserUtil.getCurrentUserId();
        String role = currentUserUtil.getCurrentRole();
        taskService.deleteTask(id, userId, role);
        return ResponseEntity.ok(ApiResponse.success("任务删除成功", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> getTask(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(taskService.getTaskById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> getTasks(
            TaskFilterRequest filter) {
        Long userId = currentUserUtil.getCurrentUserId();
        String role = currentUserUtil.getCurrentRole();
        return ResponseEntity.ok(ApiResponse.success(taskService.getTasks(filter, userId, role)));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TaskResponse>> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusChangeRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        String role = currentUserUtil.getCurrentRole();
        TaskResponse response = taskService.changeStatus(id, request, userId, role);
        return ResponseEntity.ok(ApiResponse.success("状态变更成功", response));
    }

    @GetMapping("/{id}/status-log")
    public ResponseEntity<ApiResponse<List<com.taskmgmt.entity.StatusChangeLog>>> getStatusLog(
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(taskService.getStatusChangeLog(id)));
    }

    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getOverdueTasks() {
        return ResponseEntity.ok(ApiResponse.success(taskService.getOverdueTasks()));
    }

    @GetMapping("/near-deadline")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getNearDeadlineTasks() {
        return ResponseEntity.ok(ApiResponse.success(taskService.getNearDeadlineTasks()));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportTasks(TaskFilterRequest filter) {
        Long userId = currentUserUtil.getCurrentUserId();
        String role = currentUserUtil.getCurrentRole();
        byte[] excelData = taskService.exportTasksToExcel(filter, userId, role);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tasks.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelData);
    }
}
