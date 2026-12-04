package com.example.backend.controller;

import com.example.backend.common.Result;
import com.example.backend.dto.GoalRequest;
import com.example.backend.entity.StudyGoal;
import com.example.backend.security.UserContext;
import com.example.backend.service.StudyGoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {
    private final StudyGoalService studyGoalService;

    @PostMapping
    public Result<StudyGoal> createGoal(@Valid @RequestBody GoalRequest goalRequest) {
        return Result.ok(studyGoalService.createGoal(UserContext.getUserId(), goalRequest));
    }

    @GetMapping
    public Result<List<StudyGoal>> getGoalList(@RequestParam(required = false) String status,
                                               @RequestParam(required = false) String category) {
        return Result.ok(studyGoalService.goalList(UserContext.getUserId(), status, category));
    }

    @GetMapping("/{id}")
    public Result<StudyGoal> getGoalById(@PathVariable Long id) {
        return Result.ok(studyGoalService.getGoalById(UserContext.getUserId(), id));
    }

    @PutMapping("/{id}")
    public Result<StudyGoal> updateGoal(@PathVariable Long id, @Valid @RequestBody GoalRequest goalRequest) {
        return Result.ok(studyGoalService.updateGoal(UserContext.getUserId(), id, goalRequest));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteGoal(@PathVariable Long id) {
        studyGoalService.deleteGoal(UserContext.getUserId(), id);
        return Result.ok();
    }
}
