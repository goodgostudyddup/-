package com.example.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.backend.dto.TaskRequest;
import com.example.backend.entity.StudyGoal;
import com.example.backend.entity.StudyTask;
import com.example.backend.exception.BizException;
import com.example.backend.mapper.StudyTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
/*
 * 学习任务服务接口
 */
@Service
@RequiredArgsConstructor
public class StudyTaskService {
    private final StudyTaskMapper studyTaskMapper;
    private final StudyGoalService studyGoalService;

    public StudyTask createTask(Long userId, TaskRequest req){
        StudyGoal goal = null;
        if (req.getGoalId() != null) {
            goal = studyGoalService.getGoalById(userId, req.getGoalId());
        }
        StudyTask task = new StudyTask();
        task.setUserId(userId);
        task.setGoalId(req.getGoalId());
        task.setTitle(req.getTitle().trim());
        task.setDescription(req.getDescription() != null ? req.getDescription().trim() : "");
        String category = StringUtils.hasText(req.getCategory())
                ? req.getCategory().trim()
                : (goal != null ? goal.getCategory() : "未分类");
        task.setCategory(category);
        task.setQuadrant(req.getQuadrant() != null ? req.getQuadrant() : 2);
        task.setDifficulty(req.getDifficulty() != null ? req.getDifficulty() : 3);
        task.setEstimatedMinutes(req.getEstimatedMinutes() != null ? req.getEstimatedMinutes() : 30);
        task.setPlanDate(req.getPlanDate() != null ? req.getPlanDate() : LocalDate.now());
        task.setDeadline(req.getDeadline());
        task.setStatus("TODO");
        task.setActualMinutes(0);
        task.setOverdueCount(0);
        studyTaskMapper.insert(task);
        return task;
    }

    public List<StudyTask> taskList(Long userId, LocalDate planDate, String status, String category, Integer quadrant, Long goalId){
        LambdaQueryWrapper<StudyTask> wapper = new LambdaQueryWrapper<StudyTask>()
                .eq(StudyTask::getUserId, userId)
                .eq(planDate != null, StudyTask::getPlanDate, planDate)
                .eq(StringUtils.hasText(status), StudyTask::getStatus, status)
                .eq(StringUtils.hasText(category), StudyTask::getCategory, category)
                .eq(quadrant != null, StudyTask::getQuadrant, quadrant)
                .eq(goalId != null, StudyTask::getGoalId, goalId)
                .orderByAsc(StudyTask::getQuadrant)
                .orderByAsc(StudyTask::getDeadline)
                .orderByDesc(StudyTask::getId);
        return studyTaskMapper.selectList(wapper);
    }

    public StudyTask getTaskById(Long userId, Long taskId){
        StudyTask task = studyTaskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId)){
            throw new BizException(404 ,"任务不存在");
        }
        return task;
    }

    public StudyTask updateTask(Long userId, Long taskId, TaskRequest req){
        StudyTask existing =getTaskById(userId, taskId);
        StudyGoal goal = null;
        if(req.getGoalId() != null){
            goal = studyGoalService.getGoalById(userId, req.getGoalId());
        }
        String category = StringUtils.hasText(req.getCategory())
                ? req.getCategory().trim()
                : (goal != null ? goal.getCategory() : existing.getCategory());
       studyTaskMapper.update(null, new LambdaUpdateWrapper<StudyTask>()
                .eq(StudyTask::getId, taskId)
                .eq(StudyTask::getUserId, userId)
                .set(StudyTask::getGoalId, req.getGoalId())
                .set(StudyTask::getTitle, req.getTitle().trim())
                .set(StudyTask::getDescription, req.getDescription() != null ? req.getDescription().trim() : "")
                .set(StudyTask::getCategory, category)
                .set(req.getQuadrant() != null, StudyTask::getQuadrant, req.getQuadrant())
                .set(req.getDifficulty() != null, StudyTask::getDifficulty, req.getDifficulty())
                .set(req.getEstimatedMinutes() != null, StudyTask::getEstimatedMinutes, req.getEstimatedMinutes())
                .set(req.getPlanDate() != null, StudyTask::getPlanDate, req.getPlanDate())
                .set(StudyTask::getDeadline, req.getDeadline()));

        return getTaskById(userId, taskId);
    }

    public StudyTask updateTaskStatus(Long userId, Long taskId, String status){
        StudyTask task = getTaskById(userId, taskId);
        if ("DONE".equals(task.getStatus()) && "OVERDUE".equals(status)) {
            throw new BizException(400, "已完成的任务不能变更为已逾期");
        }
        LambdaUpdateWrapper<StudyTask> wapper = new LambdaUpdateWrapper<StudyTask>()
                .eq(StudyTask::getId, taskId)
                .eq(StudyTask::getUserId, userId)
                .set(StudyTask::getStatus, status);
        studyTaskMapper.update(null, wapper);
        return getTaskById(userId, taskId);
    }

    public void deleteTask(Long userId, Long taskId){
        StudyTask task = getTaskById(userId, taskId);
        if(studyTaskMapper.delete(new LambdaQueryWrapper<StudyTask>().eq(StudyTask::getId, taskId).eq(StudyTask::getUserId, userId)) == 0){
            throw new BizException(404, "删除失败");
        }
    }
}
