package com.example.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class GoalRequest {
    @NotBlank(message = "目标名称不能为空")
    @Size(max = 100, message = "目标名称不能超过100字")
    private String title;

    @Size(max = 500, message = "目标说明不能超过500字")
    private String description;

    @Size(max = 50, message = "分类标签不能超过50字")
    private String category;

    @Min(value = 0, message = "目标时长不能为负数")
    @Max(value = 10000, message = "目标时长不能超过10000小时")
    private Integer targetHours;
    private LocalDate startDate;
    private LocalDate endDate;

    @Pattern(regexp = "^(ACTIVE|COMPLETED|ARCHIVED)$", message = "目标状态只能为 ACTIVE/COMPLETED/ARCHIVED")
    private String status;

}
