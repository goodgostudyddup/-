package com.example.backend.dto;

import lombok.Data;
//时间轴上的单个排期块
@Data
public class ScheduleItem {
    private Long taskId;
    private String title;
    private String category;
    private Integer quadrant;
    private Integer difficulty;
    private Integer priorityScore;   // 算法打分（方便前端和答辩展示排序依据）
    private String startTime;        // HH:mm，如 "09:00"
    private String endTime;          // HH:mm，如 "10:00"
    private Integer durationMinutes; // 安排时长（分钟）
    private String reason;           // 推荐理由，如 "重要紧急 · 距DDL仅1天"
}