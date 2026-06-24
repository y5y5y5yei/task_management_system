package com.taskmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StatusChangeRequest {

    @NotBlank(message = "目标状态不能为空")
    private String status;  // 目标状态

    private String remark;  // 变更备注
}
