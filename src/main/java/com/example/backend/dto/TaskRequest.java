package com.example.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TaskRequest {

    private Long goalId;
    @NotBlank(message = "任务标题不能为空")
    @Size(max = 150, message = "任务标题不能超过150字")
    private String title;

    @Size(max = 500, message = "任务描述不能超过500字")
    private String description;

    @Size(max = 50, message = "分类标签不能超过50字")
    private String category;

    @Min(value = 1, message = "四象限值必须为 1-4")
    @Max(value = 4, message = "四象限值必须为 1-4")
    private Integer quadrant;

    @Min(value = 1, message = "难度系数必须为 1-5")
    @Max(value = 5, message = "难度系数必须为 1-5")
    private Integer difficulty;

    @Min(value = 5, message = "预估时长至少5分钟")
    @Max(value = 600, message = "单任务预估时长不超过600分钟")
    private Integer estimatedMinutes;

    private LocalDate planDate;
    private LocalDateTime deadline;

}
