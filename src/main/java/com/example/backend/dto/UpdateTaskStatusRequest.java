package com.example.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateTaskStatusRequest {
    @NotBlank(message = "状态不能为空")
    @Pattern(regexp = "^(TODO|IN_PROGRESS|DONE|OVERDUE)$", message = "任务状态不合法")
    private String status;
}
