package com.taskmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskRequest {

    @NotBlank(message = "任务标题不能为空")
    @Size(max = 200, message = "标题最长200字符")
    private String title;

    private String description;

    @NotNull(message = "任务优先级不能为空")
    private String priority;  // LOW / MEDIUM / HIGH / URGENT

    private LocalDate deadline;

    private Long assigneeId;  // 指派给谁

    private String relatedNewsUrl;

    private String relatedNewsTitle;

    private String tags;
}
