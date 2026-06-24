package com.taskmgmt.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskFilterRequest {

    private String keyword;       // 关键词搜索（标题/描述）
    private String status;        // 状态筛选
    private String priority;      // 优先级筛选
    private Long assigneeId;      // 指派人筛选
    private Long creatorId;       // 创建人筛选
    private LocalDate deadlineFrom; // 截止日期起始
    private LocalDate deadlineTo;   // 截止日期截止
    private Integer page = 0;
    private Integer size = 10;
    private String sortBy = "createdAt";
    private String sortDir = "desc";
}
