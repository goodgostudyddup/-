package com.example.backend.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.backend.dto.TimeSlot;
import com.example.backend.dto.UpdateProfileRequest;
import com.example.backend.dto.UserProfileResponse;
import com.example.backend.entity.SysUser;
import com.example.backend.exception.BizException;
import com.example.backend.mapper.SysUserMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

/*
 * 用户服务接口
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final ObjectMapper objectMapper;
    private final SysUserMapper sysUserMapper;

    public UserProfileResponse getProfile(long userId){
        SysUser user = sysUserMapper.selectById(userId);

        if (user == null){
            throw new BizException(404, "用户不存在");
        }

        List<String> goalTags = parseJsonList(user.getGoalTags(), new TypeReference<List<String>>() {});
        List<TimeSlot> freeSlots = parseJsonList(user.getFreeSlots(), new TypeReference<List<TimeSlot>>() {});
        UserProfileResponse resp = new UserProfileResponse();
        resp.setUserId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setNickname(user.getNickname());
        resp.setRole(user.getRole());
        resp.setMajor(user.getMajor());
        resp.setGrade(user.getGrade());
        resp.setGoalTags(goalTags);
        resp.setFreeSlots(freeSlots);
        return resp;
    }

    public void updateProfile(Long userId, UpdateProfileRequest req){
        getUserorrThrow(userId);
        if(req.getNickname() == null && req.getMajor() == null && req.getGrade() == null && req.getGoalTags() == null ){
            return;
        }
        String goalTagsJson = null;
        if(req.getGoalTags() != null){
            List<String> cleanTags = req.getGoalTags().stream().filter(StringUtils::hasText).map(String::trim).distinct().toList();
            goalTagsJson = toJson(cleanTags);
        }
        LambdaUpdateWrapper<SysUser> wrapper = new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(req.getNickname() != null, SysUser::getNickname,
                        req.getNickname() != null ? req.getNickname().trim() : null)
                .set(req.getMajor() != null, SysUser::getMajor,
                        req.getMajor() != null ? req.getMajor().trim() : null)
                .set(req.getGrade() != null, SysUser::getGrade,
                        req.getGrade() != null ? req.getGrade().trim() : null)
                .set(goalTagsJson != null, SysUser::getGoalTags, goalTagsJson);;
                sysUserMapper.update(null,wrapper);
    }

    public List<TimeSlot> getFreeSlots(long userId){
        SysUser user = getUserorrThrow(userId);
        return parseJsonList(user.getFreeSlots(), new TypeReference<List<TimeSlot>>() {});
    }

    public List<TimeSlot> updateFreeSlots(long userId, List<TimeSlot> slots){
        getUserorrThrow(userId);
        for (TimeSlot slot : slots) {
            LocalTime start = LocalTime.parse(slot.getStart());
            LocalTime end = LocalTime.parse(slot.getEnd());
            if(!start.isBefore(end)){
                throw new BizException(400, "开始时间必须早于结束时间"+slot.getStart()+" "+slot.getEnd());
            }
        }
        List<TimeSlot> sorted = slots.stream()
                .sorted(Comparator.comparing(slot -> LocalTime.parse(slot.getStart())))
                .toList();
        for (int i = 1; i < sorted.size(); i++) {
            TimeSlot prev = sorted.get(i - 1);
            TimeSlot curr = sorted.get(i);
            LocalTime prevEnd = LocalTime.parse(prev.getEnd());
            LocalTime currStart = LocalTime.parse(curr.getStart());
            if (prevEnd.isAfter(currStart)) {
                throw new BizException(400, "空闲时段存在重叠: "
                        + prev.getStart() + "-" + prev.getEnd()
                        + " 与 " + curr.getStart() + "-" + curr.getEnd());
            }
        }
        LambdaUpdateWrapper<SysUser> wrapper = new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getFreeSlots, toJson(sorted));
        sysUserMapper.update(null, wrapper);

        return sorted;
    }


    private <T> List<T> parseJsonList(String json, TypeReference<List<T>> typeRef) {
        if (!StringUtils.hasText(json)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, typeRef);
        } catch (JsonProcessingException e) {
            throw new BizException(500, "用户配置 JSON 解析失败");
        }
    }

    private SysUser getUserorrThrow(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        return user;
    }

    private String toJson(Object obj) {
        try{
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new BizException(500, "JSON 序列化失败");
        }
    }

}
