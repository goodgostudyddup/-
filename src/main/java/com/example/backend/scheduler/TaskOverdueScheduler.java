package com.example.backend.scheduler;

import com.example.backend.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/*
 * 任务逾期调度器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskOverdueScheduler {

    private final ScheduleService scheduleService;

    @Scheduled(cron = "0 5 0 * * ?", zone = "Asia/Shanghai")
    public void rolloverOverdueTasks() {
        int count = scheduleService.rolloverOverdueTasks(LocalDate.now());
        log.info("凌晨逾期任务顺延执行完成，共顺延 {} 条任务", count);
    }
}