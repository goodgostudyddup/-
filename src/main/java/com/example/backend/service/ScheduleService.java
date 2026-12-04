package com.example.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.backend.dto.DailyScheduleResponse;
import com.example.backend.dto.ScheduleItem;
import com.example.backend.dto.TimeSlot;
import com.example.backend.entity.StudyTask;
import com.example.backend.mapper.StudyTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/*
 * 排期服务接口
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleService {

    private static final int BREAK_MINUTES = 10;
    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");
    private static final List<TimeSlot> DEFAULT_SLOTS = List.of(
            new TimeSlot("09:00", "11:30"),
            new TimeSlot("14:00", "17:00"),
            new TimeSlot("19:00", "21:00")
    );

    private final StudyTaskMapper studyTaskMapper;
    private final UserService userService;

    /**
     * 生成指定日期（默认今日）的智能推荐学习计划
     */
    public DailyScheduleResponse generateDailySchedule(Long userId, LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();

        // 1. 获取用户空闲时段（未配置时使用默认时段兜底）
        List<TimeSlot> userSlots = userService.getFreeSlots(userId);
        boolean usingDefault = userSlots.isEmpty();
        List<TimeSlot> effectiveSlots = usingDefault ? DEFAULT_SLOTS : userSlots;

        // 2. 初始化可变时间窗口（记录每个窗口当前的游标和结束时间）
        List<SlotWindow> windows = new ArrayList<>();
        int totalFreeMinutes = 0;
        for (TimeSlot slot : effectiveSlots) {
            LocalTime start = LocalTime.parse(slot.getStart());
            LocalTime end = LocalTime.parse(slot.getEnd());
            windows.add(new SlotWindow(start, end));
            totalFreeMinutes += (int) Duration.between(start, end).toMinutes();
        }

        // 3. 查询待排期的未完成任务（计划日期为空或 <= 目标日期）
        List<StudyTask> candidates = studyTaskMapper.selectList(
                new LambdaQueryWrapper<StudyTask>()
                        .eq(StudyTask::getUserId, userId)
                        .in(StudyTask::getStatus, List.of("TODO", "IN_PROGRESS", "OVERDUE"))
                        .and(w -> w.isNull(StudyTask::getPlanDate)
                                .or()
                                .le(StudyTask::getPlanDate, targetDate))
        );

        // 4. 计算优先级得分并降序排序
        record ScoredTask(StudyTask task, int score, int remainingMinutes, String reason) {}

        List<ScoredTask> scoredTasks = candidates.stream()
                .map(task -> {
                    int score = calculatePriorityScore(task, targetDate);
                    int est = task.getEstimatedMinutes() != null ? task.getEstimatedMinutes() : 30;
                    int act = task.getActualMinutes() != null ? task.getActualMinutes() : 0;
                    int remaining = Math.max(5, est - act);
                    String reason = buildReason(task, targetDate);
                    return new ScoredTask(task, score, remaining, reason);
                })
                .sorted(Comparator.comparingInt(ScoredTask::score).reversed()
                        .thenComparing(st -> st.task().getDeadline(),
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparingInt(ScoredTask::remainingMinutes))
                .toList();

        // 5. 贪心时间片分配（First-Fit + 任务间休息缓冲）
        List<ScheduleItem> schedule = new ArrayList<>();
        List<StudyTask> unscheduled = new ArrayList<>();
        int scheduledMinutes = 0;

        for (ScoredTask st : scoredTasks) {
            boolean placed = false;
            for (SlotWindow window : windows) {
                if (window.remainingMinutes() >= st.remainingMinutes()) {
                    LocalTime start = window.cursor;
                    LocalTime end = start.plusMinutes(st.remainingMinutes());

                    ScheduleItem item = new ScheduleItem();
                    item.setTaskId(st.task().getId());
                    item.setTitle(st.task().getTitle());
                    item.setCategory(st.task().getCategory());
                    item.setQuadrant(st.task().getQuadrant());
                    item.setDifficulty(st.task().getDifficulty());
                    item.setPriorityScore(st.score());
                    item.setStartTime(start.format(HH_MM));
                    item.setEndTime(end.format(HH_MM));
                    item.setDurationMinutes(st.remainingMinutes());
                    item.setReason(st.reason());
                    schedule.add(item);

                    // 游标后移：任务时长 + 10 分钟休息间隔（不超过窗口上限）
                    LocalTime nextCursor = end.plusMinutes(BREAK_MINUTES);
                    window.cursor = (nextCursor.isBefore(end) || nextCursor.isAfter(window.end))
                            ? window.end
                            : nextCursor;

                    scheduledMinutes += st.remainingMinutes();
                    placed = true;
                    break;
                }
            }
            if (!placed) {
                unscheduled.add(st.task());
            }
        }

        // 6. 按开始时间排序，直接适配前端时间轴展示
        schedule.sort(Comparator.comparing(ScheduleItem::getStartTime));

        DailyScheduleResponse resp = new DailyScheduleResponse();
        resp.setDate(targetDate);
        resp.setUsingDefaultSlots(usingDefault);
        resp.setTotalFreeMinutes(totalFreeMinutes);
        resp.setScheduledMinutes(scheduledMinutes);
        resp.setSchedule(schedule);
        resp.setUnscheduledTasks(unscheduled);
        return resp;
    }

    /**
     * 逾期任务自动顺延（全量，供凌晨定时任务调用）
     */
    public int rolloverOverdueTasks(LocalDate today) {
        return studyTaskMapper.update(null, new LambdaUpdateWrapper<StudyTask>()
                .lt(StudyTask::getPlanDate, today)
                .in(StudyTask::getStatus, List.of("TODO", "IN_PROGRESS", "OVERDUE"))
                .set(StudyTask::getPlanDate, today)
                .set(StudyTask::getStatus, "OVERDUE")
                .setSql("overdue_count = overdue_count + 1"));
    }

    /**
     * 多因子任务优先级打分模型
     */
    public int calculatePriorityScore(StudyTask task, LocalDate baseDate) {
        // 1. 四象限基础分
        int quadrant = task.getQuadrant() != null ? task.getQuadrant() : 2;
        int quadrantScore = switch (quadrant) {
            case 1 -> 40;
            case 2 -> 30;
            case 3 -> 20;
            default -> 10;
        };

        // 2. DDL 紧迫度加分
        int ddlScore = 0;
        LocalDateTime deadline = task.getDeadline();
        if (deadline != null) {
            long daysLeft = ChronoUnit.DAYS.between(baseDate, deadline.toLocalDate());
            if (daysLeft <= 0) {
                ddlScore = 35;
            } else if (daysLeft == 1) {
                ddlScore = 30;
            } else if (daysLeft <= 3) {
                ddlScore = 20;
            } else if (daysLeft <= 7) {
                ddlScore = 10;
            } else {
                ddlScore = 5;
            }
        }

        // 3. 历史逾期惩罚加分（封顶 15 分）
        int overdueCount = task.getOverdueCount() != null ? task.getOverdueCount() : 0;
        int overdueScore = Math.min(overdueCount * 5, 15);

        // 4. 难度加分（1-5 级，每级 3 分）
        int difficulty = task.getDifficulty() != null ? task.getDifficulty() : 3;
        int difficultyScore = difficulty * 3;

        return quadrantScore + ddlScore + overdueScore + difficultyScore;
    }

    private String buildReason(StudyTask task, LocalDate baseDate) {
        List<String> parts = new ArrayList<>();
        int q = task.getQuadrant() != null ? task.getQuadrant() : 2;
        if (q == 1) parts.add("重要紧急");
        else if (q == 2) parts.add("重要不紧急");
        else if (q == 3) parts.add("紧急不重要");

        if (task.getDeadline() != null) {
            long daysLeft = ChronoUnit.DAYS.between(baseDate, task.getDeadline().toLocalDate());
            if (daysLeft < 0) parts.add("已逾期");
            else if (daysLeft == 0) parts.add("今日截止");
            else if (daysLeft <= 3) parts.add("距DDL仅" + daysLeft + "天");
        }
        if (task.getOverdueCount() != null && task.getOverdueCount() > 0) {
            parts.add("已顺延" + task.getOverdueCount() + "次");
        }
        return parts.isEmpty() ? "常规安排" : String.join(" · ", parts);
    }

    private static class SlotWindow {
        LocalTime cursor;
        final LocalTime end;

        SlotWindow(LocalTime start, LocalTime end) {
            this.cursor = start;
            this.end = end;
        }

        int remainingMinutes() {
            if (!cursor.isBefore(end)) {
                return 0;
            }
            return (int) Duration.between(cursor, end).toMinutes();
        }
    }
}