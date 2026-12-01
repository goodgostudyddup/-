package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("focus_session")
public class FocusSession {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long taskId;
    private String category;
    private String mode;
    private Integer targetMinutes;
    private Boolean strictMode;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime lastPauseTime;
    private Integer pauseSeconds;
    private Integer validSeconds;
    private String interruptReason;
    private Integer switchCount;
    private Integer awaySeconds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
