package com.example.backend.controller;

import com.example.backend.common.Result;
import com.example.backend.dto.TimeSlot;
import com.example.backend.dto.UpdateFreeSlotsRequest;
import com.example.backend.dto.UpdateProfileRequest;
import com.example.backend.dto.UserProfileResponse;
import com.example.backend.entity.SysUser;
import com.example.backend.security.UserContext;
import com.example.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public Result<UserProfileResponse> getProfile(){
        return Result.ok(userService.getProfile(UserContext.getUserId()));
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileRequest req){
        userService.updateProfile(UserContext.getUserId(), req);
        return Result.ok();
    }

    @GetMapping("/free-slots")
    public Result<List<TimeSlot>> getFreeSlots() {
        return Result.ok(userService.getFreeSlots(UserContext.getUserId()));
    }

    @PutMapping("/free-slots")
    public Result<List<TimeSlot>> updateFreeSlots(@Valid @RequestBody UpdateFreeSlotsRequest req) {
        return Result.ok(userService.updateFreeSlots(UserContext.getUserId(), req.getFreeSlots()));
    }

}
