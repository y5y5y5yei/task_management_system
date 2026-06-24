package com.taskmgmt.service;

import com.taskmgmt.dto.*;
import com.taskmgmt.entity.StatusChangeLog;
import com.taskmgmt.entity.Task;
import com.taskmgmt.entity.User;
import com.taskmgmt.repository.StatusChangeLogRepository;
import com.taskmgmt.repository.TaskRepository;
import com.taskmgmt.repository.UserRepository;
import com.taskmgmt.util.ExcelExportUtil;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final StatusChangeLogRepository statusChangeLogRepository;
    private final ExcelExportUtil excelExportUtil;

    @Transactional
    public TaskResponse createTask(TaskRequest request, Long creatorId) {
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(Task.Status.TODO)
                .priority(Task.Priority.valueOf(request.getPriority().toUpperCase()))
                .deadline(request.getDeadline())
                .creatorId(creatorId)
                .assigneeId(request.getAssigneeId())
                .relatedNewsUrl(request.getRelatedNewsUrl())
                .relatedNewsTitle(request.getRelatedNewsTitle())
                .tags(request.getTags())
                .build();

        task = taskRepository.save(task);
        return convertToResponse(task);
    }

    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request, Long userId, String role) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("任务不存在"));

        // 权限检查：导师可编辑自己创建的，实习生可编辑被指派的
        if (!hasEditPermission(task, userId, role)) {
            throw new RuntimeException("无权限编辑此任务");
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(Task.Priority.valueOf(request.getPriority().toUpperCase()));
        task.setDeadline(request.getDeadline());
        task.setAssigneeId(request.getAssigneeId());
        task.setRelatedNewsUrl(request.getRelatedNewsUrl());
        task.setRelatedNewsTitle(request.getRelatedNewsTitle());
        task.setTags(request.getTags());

        task = taskRepository.save(task);
        return convertToResponse(task);
    }

    @Transactional
    public void deleteTask(Long id, Long userId, String role) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("任务不存在"));

        // 只有创建者或导师可以删除
        if (!role.equals("MENTOR") && !task.getCreatorId().equals(userId)) {
            throw new RuntimeException("无权限删除此任务");
        }

        taskRepository.delete(task);
    }

    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("任务不存在"));
        return convertToResponse(task);
    }

    public PageResponse<TaskResponse> getTasks(TaskFilterRequest filter, Long userId, String role) {
        Specification<Task> spec = buildSpecification(filter, userId, role);

        Sort sort = Sort.by(
                filter.getSortDir().equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC,
                filter.getSortBy()
        );

        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize(), sort);
        Page<Task> page = taskRepository.findAll(spec, pageable);

        List<TaskResponse> content = page.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return PageResponse.<TaskResponse>builder()
                .content(content)
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .currentPage(page.getNumber())
                .size(page.getSize())
                .build();
    }

    @Transactional
    public TaskResponse changeStatus(Long taskId, StatusChangeRequest request, Long userId, String role) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("任务不存在"));

        Task.Status newStatus;
        try {
            newStatus = Task.Status.valueOf(request.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("无效的状态值");
        }

        // 验证状态流转是否合法
        validateStatusTransition(task.getStatus(), newStatus, role);

        String oldStatus = task.getStatus().name();
        task.setStatus(newStatus);
        task = taskRepository.save(task);

        // 记录状态变更日志
        StatusChangeLog changeLog = StatusChangeLog.builder()
                .taskId(taskId)
                .fromStatus(oldStatus)
                .toStatus(newStatus.name())
                .changedBy(userId)
                .changedAt(java.time.LocalDateTime.now())
                .remark(request.getRemark())
                .build();
        statusChangeLogRepository.save(changeLog);

        return convertToResponse(task);
    }

    private void validateStatusTransition(Task.Status from, Task.Status to, String role) {
        // 定义合法的状态流转
        // TODO -> IN_PROGRESS -> IN_REVIEW -> DONE
        // 任何状态 -> CANCELLED (仅导师)
        // IN_REVIEW -> IN_PROGRESS (审核不通过打回)

        if (to == Task.Status.CANCELLED && !role.equals("MENTOR")) {
            throw new RuntimeException("只有导师可以取消任务");
        }

        if (from == Task.Status.DONE || from == Task.Status.CANCELLED) {
            throw new RuntimeException("已完成或已取消的任务不能变更状态");
        }

        // 允许的流转路径
        boolean valid = switch (from) {
            case TODO -> to == Task.Status.IN_PROGRESS || to == Task.Status.CANCELLED;
            case IN_PROGRESS -> to == Task.Status.IN_REVIEW || to == Task.Status.TODO || to == Task.Status.CANCELLED;
            case IN_REVIEW -> to == Task.Status.DONE || to == Task.Status.IN_PROGRESS || to == Task.Status.CANCELLED;
            default -> false;
        };

        if (!valid) {
            throw new RuntimeException("不允许从 " + from.name() + " 变更为 " + to.name());
        }
    }

    public List<StatusChangeLog> getStatusChangeLog(Long taskId) {
        return statusChangeLogRepository.findByTaskIdOrderByChangedAtDesc(taskId);
    }

    public List<TaskResponse> getOverdueTasks() {
        List<Task.Status> doneStatuses = List.of(Task.Status.DONE, Task.Status.CANCELLED);
        return taskRepository.findOverdueTasks(LocalDate.now(), doneStatuses)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<TaskResponse> getNearDeadlineTasks() {
        LocalDate today = LocalDate.now();
        List<Task.Status> doneStatuses = List.of(Task.Status.DONE, Task.Status.CANCELLED);
        return taskRepository.findNearDeadlineTasks(today, today.plusDays(3), doneStatuses)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public byte[] exportTasksToExcel(TaskFilterRequest filter, Long userId, String role) {
        Specification<Task> spec = buildSpecification(filter, userId, role);
        List<Task> tasks = taskRepository.findAll(spec);
        return excelExportUtil.exportTasks(tasks);
    }

    private Specification<Task> buildSpecification(TaskFilterRequest filter, Long userId, String role) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 角色过滤：实习生只能看自己被指派的任务
            if ("INTERN".equals(role)) {
                predicates.add(cb.equal(root.get("assigneeId"), userId));
            } else if ("MENTOR".equals(role)) {
                // 导师可以看到自己创建的和其实习生被指派的任务
                List<Long> internIds = userRepository.findByMentorId(userId)
                        .stream().map(User::getId).collect(Collectors.toList());
                if (internIds.isEmpty()) {
                    predicates.add(cb.equal(root.get("creatorId"), userId));
                } else {
                    predicates.add(cb.or(
                            cb.equal(root.get("creatorId"), userId),
                            root.get("assigneeId").in(internIds)
                    ));
                }
            }

            // 关键词搜索
            if (filter.getKeyword() != null && !filter.getKeyword().isEmpty()) {
                Predicate titleLike = cb.like(cb.lower(root.get("title")),
                        "%" + filter.getKeyword().toLowerCase() + "%");
                Predicate descLike = cb.like(cb.lower(root.get("description")),
                        "%" + filter.getKeyword().toLowerCase() + "%");
                predicates.add(cb.or(titleLike, descLike));
            }

            // 状态筛选
            if (filter.getStatus() != null && !filter.getStatus().isEmpty()) {
                predicates.add(cb.equal(root.get("status"), Task.Status.valueOf(filter.getStatus().toUpperCase())));
            }

            // 优先级筛选
            if (filter.getPriority() != null && !filter.getPriority().isEmpty()) {
                predicates.add(cb.equal(root.get("priority"), Task.Priority.valueOf(filter.getPriority().toUpperCase())));
            }

            // 指派人筛选
            if (filter.getAssigneeId() != null) {
                predicates.add(cb.equal(root.get("assigneeId"), filter.getAssigneeId()));
            }

            // 创建人筛选
            if (filter.getCreatorId() != null) {
                predicates.add(cb.equal(root.get("creatorId"), filter.getCreatorId()));
            }

            // 截止日期范围
            if (filter.getDeadlineFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("deadline"), filter.getDeadlineFrom()));
            }
            if (filter.getDeadlineTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("deadline"), filter.getDeadlineTo()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private boolean hasEditPermission(Task task, Long userId, String role) {
        if ("MENTOR".equals(role)) {
            return true; // 导师可编辑所有可见任务
        }
        return task.getAssigneeId() != null && task.getAssigneeId().equals(userId);
    }

    private TaskResponse convertToResponse(Task task) {
        String creatorName = userRepository.findById(task.getCreatorId())
                .map(User::getName).orElse("未知");

        String assigneeName = task.getAssigneeId() != null
                ? userRepository.findById(task.getAssigneeId()).map(User::getName).orElse("未知")
                : null;

        LocalDate today = LocalDate.now();
        boolean overdue = task.getDeadline() != null
                && task.getDeadline().isBefore(today)
                && task.getStatus() != Task.Status.DONE
                && task.getStatus() != Task.Status.CANCELLED;

        boolean nearDeadline = task.getDeadline() != null
                && !overdue
                && !task.getDeadline().isAfter(today.plusDays(3))
                && task.getStatus() != Task.Status.DONE
                && task.getStatus() != Task.Status.CANCELLED;

        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus().name())
                .priority(task.getPriority().name())
                .deadline(task.getDeadline())
                .creatorId(task.getCreatorId())
                .creatorName(creatorName)
                .assigneeId(task.getAssigneeId())
                .assigneeName(assigneeName)
                .relatedNewsUrl(task.getRelatedNewsUrl())
                .relatedNewsTitle(task.getRelatedNewsTitle())
                .tags(task.getTags())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .nearDeadline(nearDeadline)
                .overdue(overdue)
                .build();
    }
}
