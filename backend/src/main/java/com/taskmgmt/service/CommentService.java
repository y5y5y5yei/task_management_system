package com.taskmgmt.service;

import com.taskmgmt.dto.CommentRequest;
import com.taskmgmt.dto.CommentResponse;
import com.taskmgmt.entity.TaskComment;
import com.taskmgmt.entity.User;
import com.taskmgmt.repository.TaskCommentRepository;
import com.taskmgmt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final TaskCommentRepository commentRepository;
    private final UserRepository userRepository;

    @Transactional
    public CommentResponse addComment(Long taskId, Long userId, CommentRequest request) {
        TaskComment comment = TaskComment.builder()
                .taskId(taskId)
                .userId(userId)
                .content(request.getContent())
                .build();

        comment = commentRepository.save(comment);

        User user = userRepository.findById(userId).orElse(null);

        return CommentResponse.builder()
                .id(comment.getId())
                .taskId(comment.getTaskId())
                .userId(comment.getUserId())
                .userName(user != null ? user.getName() : "未知")
                .userRole(user != null ? user.getRole().name() : "")
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    public List<CommentResponse> getCommentsByTaskId(Long taskId) {
        List<TaskComment> comments = commentRepository.findByTaskIdOrderByCreatedAtDesc(taskId);
        return comments.stream().map(comment -> {
            User user = userRepository.findById(comment.getUserId()).orElse(null);
            return CommentResponse.builder()
                    .id(comment.getId())
                    .taskId(comment.getTaskId())
                    .userId(comment.getUserId())
                    .userName(user != null ? user.getName() : "未知")
                    .userRole(user != null ? user.getRole().name() : "")
                    .content(comment.getContent())
                    .createdAt(comment.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }
}
