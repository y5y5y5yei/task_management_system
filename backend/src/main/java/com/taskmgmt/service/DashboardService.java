package com.taskmgmt.service;

import com.taskmgmt.dto.DashboardResponse;
import com.taskmgmt.entity.Task;
import com.taskmgmt.entity.User;
import com.taskmgmt.repository.TaskRepository;
import com.taskmgmt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public DashboardResponse getDashboard(Long userId, String role) {
        List<Task> allTasks;
        List<Task.Status> doneStatuses = List.of(Task.Status.DONE, Task.Status.CANCELLED);

        if ("INTERN".equals(role)) {
            allTasks = taskRepository.findByAssigneeId(userId);
        } else {
            // 导师看所有
            allTasks = taskRepository.findAll();
        }

        // 基本统计
        long totalTasks = allTasks.size();
        long todoCount = allTasks.stream().filter(t -> t.getStatus() == Task.Status.TODO).count();
        long inProgressCount = allTasks.stream().filter(t -> t.getStatus() == Task.Status.IN_PROGRESS).count();
        long inReviewCount = allTasks.stream().filter(t -> t.getStatus() == Task.Status.IN_REVIEW).count();
        long doneCount = allTasks.stream().filter(t -> t.getStatus() == Task.Status.DONE).count();
        long cancelledCount = allTasks.stream().filter(t -> t.getStatus() == Task.Status.CANCELLED).count();

        // 逾期统计
        LocalDate today = LocalDate.now();
        long overdueCount = allTasks.stream()
                .filter(t -> t.getDeadline() != null && t.getDeadline().isBefore(today)
                        && t.getStatus() != Task.Status.DONE && t.getStatus() != Task.Status.CANCELLED)
                .count();

        long nearDeadlineCount = allTasks.stream()
                .filter(t -> t.getDeadline() != null
                        && !t.getDeadline().isBefore(today)
                        && !t.getDeadline().isAfter(today.plusDays(3))
                        && t.getStatus() != Task.Status.DONE && t.getStatus() != Task.Status.CANCELLED)
                .count();

        // 按优先级统计
        Map<String, Long> priorityStats = new LinkedHashMap<>();
        priorityStats.put("LOW", allTasks.stream().filter(t -> t.getPriority() == Task.Priority.LOW).count());
        priorityStats.put("MEDIUM", allTasks.stream().filter(t -> t.getPriority() == Task.Priority.MEDIUM).count());
        priorityStats.put("HIGH", allTasks.stream().filter(t -> t.getPriority() == Task.Priority.HIGH).count());
        priorityStats.put("URGENT", allTasks.stream().filter(t -> t.getPriority() == Task.Priority.URGENT).count());

        // 最近7天任务趋势
        Map<String, Long> recentTaskTrend = new LinkedHashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateKey = date.format(formatter);
            long count = allTasks.stream()
                    .filter(t -> t.getCreatedAt() != null
                            && t.getCreatedAt().toLocalDate().equals(date))
                    .count();
            recentTaskTrend.put(dateKey, count);
        }

        // 实习生完成率排名
        Map<String, Double> internCompletionRate = new LinkedHashMap<>();
        List<User> interns = userRepository.findByRole(User.Role.INTERN);
        for (User intern : interns) {
            long total = allTasks.stream().filter(t -> intern.getId().equals(t.getAssigneeId())).count();
            long done = allTasks.stream()
                    .filter(t -> intern.getId().equals(t.getAssigneeId()) && t.getStatus() == Task.Status.DONE)
                    .count();
            double rate = total > 0 ? Math.round((double) done / total * 100.0) / 100.0 : 0.0;
            internCompletionRate.put(intern.getName(), rate);
        }

        return DashboardResponse.builder()
                .totalTasks(totalTasks)
                .todoCount(todoCount)
                .inProgressCount(inProgressCount)
                .inReviewCount(inReviewCount)
                .doneCount(doneCount)
                .cancelledCount(cancelledCount)
                .overdueCount(overdueCount)
                .nearDeadlineCount(nearDeadlineCount)
                .priorityStats(priorityStats)
                .recentTaskTrend(recentTaskTrend)
                .internCompletionRate(internCompletionRate)
                .build();
    }
}
