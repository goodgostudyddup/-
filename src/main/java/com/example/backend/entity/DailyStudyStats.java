package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("daily_study_stats")
public class DailyStudyStats {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private LocalDate statDate;
    private String category;
    private Integer totalFocusSeconds;
    private Integer sessionCount;
    private Integer completedCount;
    private Integer interruptedCount;
    private Integer switchCount;
    private Integer awaySeconds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
