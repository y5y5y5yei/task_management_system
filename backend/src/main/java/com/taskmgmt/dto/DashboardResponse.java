package com.taskmgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    private long totalTasks;
    private long todoCount;
    private long inProgressCount;
    private long inReviewCount;
    private long doneCount;
    private long cancelledCount;

    private long overdueCount;
    private long nearDeadlineCount;

    // 按优先级统计
    private Map<String, Long> priorityStats;

    // 最近7天每日新建任务数
    private Map<String, Long> recentTaskTrend;

    // 实习生任务完成率排名
    private Map<String, Double> internCompletionRate;
}
