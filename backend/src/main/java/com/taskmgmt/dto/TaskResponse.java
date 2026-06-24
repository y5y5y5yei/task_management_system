package com.taskmgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private String status;
    private String priority;
    private LocalDate deadline;
    private Long creatorId;
    private String creatorName;
    private Long assigneeId;
    private String assigneeName;
    private String relatedNewsUrl;
    private String relatedNewsTitle;
    private String tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 是否临近截止日期
    private Boolean nearDeadline;
    // 是否已逾期
    private Boolean overdue;
}
