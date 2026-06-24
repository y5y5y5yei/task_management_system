package com.taskmgmt.controller;

import com.taskmgmt.dto.ApiResponse;
import com.taskmgmt.dto.CommentRequest;
import com.taskmgmt.dto.CommentResponse;
import com.taskmgmt.service.CommentService;
import com.taskmgmt.util.CurrentUserUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final CurrentUserUtil currentUserUtil;

    @PostMapping
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(
            @PathVariable Long taskId,
            @Valid @RequestBody CommentRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        CommentResponse comment = commentService.addComment(taskId, userId, request);
        return ResponseEntity.ok(ApiResponse.success("评论成功", comment));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getComments(@PathVariable Long taskId) {
        return ResponseEntity.ok(ApiResponse.success(commentService.getCommentsByTaskId(taskId)));
    }
}
