package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("study_task")
public class StudyTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long goalId;
    private String title;
    private String description;
    private String category;
    private Integer quadrant;
    private Integer difficulty;
    private Integer estimatedMinutes;
    private Integer actualMinutes;
    private LocalDate planDate;
    private LocalDateTime deadline;
    private String status;
    private Integer overdueCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
