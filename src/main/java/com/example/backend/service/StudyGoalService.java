package com.example.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.backend.dto.GoalRequest;
import com.example.backend.entity.StudyGoal;
import com.example.backend.entity.StudyTask;
import com.example.backend.exception.BizException;
import com.example.backend.mapper.StudyGoalMapper;
import com.example.backend.mapper.StudyTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
/*
 * 学习目标服务接口
 */
@Service
@RequiredArgsConstructor
public class StudyGoalService {
    private final StudyTaskMapper studyTaskMapper;
    private final StudyGoalMapper studyGoalMapper;

    public StudyGoal createGoal(Long userId, GoalRequest req){
        if (req.getStartDate() != null
                && req.getEndDate() != null
                && req.getStartDate().isAfter(req.getEndDate())){
            throw new BizException(400,"开始时间不能晚于结束时间");
        }
        StudyGoal studyGoal = new StudyGoal();
        studyGoal.setUserId(userId);
        studyGoal.setTitle(req.getTitle());
        studyGoal.setDescription(req.getDescription());
        studyGoal.setCategory(StringUtils.hasText(req.getCategory()) ? req.getCategory() : "未分类");
        studyGoal.setTargetHours(req.getTargetHours() != null ? req.getTargetHours() : 0);
        studyGoal.setStartDate(req.getStartDate());
        studyGoal.setEndDate(req.getEndDate());
        studyGoal.setStatus(StringUtils.hasText(req.getStatus()) ? req.getStatus() : "ACTIVE");
        studyGoalMapper.insert(studyGoal);
        return studyGoal;
    }

    public List<StudyGoal> goalList(Long userId , String status , String category){
        LambdaQueryWrapper<StudyGoal> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StudyGoal::getUserId,userId)
                .eq(StringUtils.hasText(status),StudyGoal::getStatus,status)
                .eq(StringUtils.hasText(category),StudyGoal::getCategory,category)
                .orderByDesc(StudyGoal :: getCreatedAt);
        return studyGoalMapper.selectList(queryWrapper);

    }

    public StudyGoal getGoalById(Long userId, Long goalId){
        StudyGoal studyGoal = studyGoalMapper
                .selectOne(new LambdaQueryWrapper<StudyGoal>()
                        .eq(StudyGoal::getUserId,userId)
                        .eq(StudyGoal::getId,goalId));

        if (studyGoal == null){
            throw new BizException(404,"目标不存在");
        }
        return studyGoal;
    }

    public StudyGoal updateGoal(Long userId,Long goalId,GoalRequest req){

        if(req != null){
            if(req.getStartDate() !=null
                    && req.getEndDate() != null
                    && req.getStartDate().isAfter(req.getEndDate())){

                throw new BizException(400,"开始时间不能晚于结束时间");
            }
            studyGoalMapper.update(null, new LambdaUpdateWrapper<StudyGoal>()
                    .eq(StudyGoal::getId, goalId)
                    .eq(StudyGoal::getUserId, userId)
                    .set(StudyGoal::getTitle, req.getTitle())
                    .set(req.getDescription() != null, StudyGoal::getDescription, req.getDescription())
                    .set(StringUtils.hasText(req.getCategory()), StudyGoal::getCategory, req.getCategory())
                    .set(req.getTargetHours() != null, StudyGoal::getTargetHours, req.getTargetHours())
                    .set(StudyGoal::getStartDate, req.getStartDate())
                    .set(StudyGoal::getEndDate, req.getEndDate())
                    .set(StringUtils.hasText(req.getStatus()), StudyGoal::getStatus, req.getStatus()));
        }else {
            throw new BizException(404,"目标不存在");
        }

        return getGoalById(userId,goalId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteGoal(Long userId,Long goalId){
        getGoalById(userId,goalId);
        studyTaskMapper.update(null, new LambdaUpdateWrapper<StudyTask>()
                    .eq(StudyTask::getUserId, userId)
                    .eq(StudyTask::getGoalId, goalId)
                    .set(StudyTask::getGoalId, null));
        studyGoalMapper.delete(new LambdaQueryWrapper<StudyGoal>()
                    .eq(StudyGoal::getUserId,userId)
                    .eq(StudyGoal::getId,goalId));

    }

}
