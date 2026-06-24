package com.taskmgmt.service;

import com.taskmgmt.entity.Task;
import com.taskmgmt.entity.User;
import com.taskmgmt.repository.TaskRepository;
import com.taskmgmt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    /**
     * 每天早上9点检查截止日期提醒
     * 在控制台输出提醒信息（生产环境可替换为邮件/消息推送）
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkDeadlineReminders() {
        log.info("=== 开始检查截止日期提醒 ===");

        LocalDate today = LocalDate.now();
        LocalDate threeDaysLater = today.plusDays(3);
        List<Task.Status> doneStatuses = List.of(Task.Status.DONE, Task.Status.CANCELLED);

        // 逾期任务
        List<Task> overdueTasks = taskRepository.findOverdueTasks(today, doneStatuses);
        for (Task task : overdueTasks) {
            String assigneeName = "未知";
            if (task.getAssigneeId() != null) {
                assigneeName = userRepository.findById(task.getAssigneeId())
                        .map(User::getName).orElse("未知");
            }
            log.warn("⚠️ 逾期提醒: 任务[{}] 已逾期，截止日期: {}，指派人: {}",
                    task.getTitle(), task.getDeadline(), assigneeName);
        }

        // 即将到期任务
        List<Task> nearDeadlineTasks = taskRepository.findNearDeadlineTasks(today, threeDaysLater, doneStatuses);
        for (Task task : nearDeadlineTasks) {
            String assigneeName = "未知";
            if (task.getAssigneeId() != null) {
                assigneeName = userRepository.findById(task.getAssigneeId())
                        .map(User::getName).orElse("未知");
            }
            log.info("📋 即将到期提醒: 任务[{}] 将于{}到期，指派人: {}",
                    task.getTitle(), task.getDeadline(), assigneeName);
        }

        log.info("=== 截止日期检查完成，逾期: {}，即将到期: {} ===",
                overdueTasks.size(), nearDeadlineTasks.size());
    }
}
