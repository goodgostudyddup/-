package com.example.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
//
//  修改学业画像
//
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Long userId;
    private String username;
    private String nickname;
    private String role;
    private String major;
    private String grade;
    private List<String> goalTags;
    private List<TimeSlot> freeSlots;
}
