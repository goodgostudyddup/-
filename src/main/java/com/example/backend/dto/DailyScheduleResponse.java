package com.example.backend.dto;

import com.example.backend.entity.StudyTask;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
//今日智能排期完整结果
@Data
public class DailyScheduleResponse {
    private LocalDate date;
    private Boolean usingDefaultSlots;      // 用户未配置空闲时段时，是否使用了默认时段
    private Integer totalFreeMinutes;       // 今日总可用分钟数
    private Integer scheduledMinutes;       // 已排入任务总分钟数
    private List<ScheduleItem> schedule;    // 按时间顺序排好的今日推荐时间表
    private List<StudyTask> unscheduledTasks; // 时间不够未排入的任务列表
}