package com.example.backend.controller;

import com.example.backend.common.Result;
import com.example.backend.dto.TaskRequest;
import com.example.backend.dto.UpdateTaskStatusRequest;
import com.example.backend.entity.StudyTask;
import com.example.backend.security.UserContext;
import com.example.backend.service.StudyTaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final StudyTaskService taskService;
    @PostMapping
    public Result<StudyTask> createTask(@Valid @RequestBody TaskRequest taskRequest){
        return Result.ok(taskService.createTask(UserContext.getUserId(), taskRequest));
    }

    @GetMapping
    public Result<List<StudyTask>> getTaskList(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate planDate,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer quadrant,
            @RequestParam(required = false) Long goalId) {
        return Result.ok(taskService.taskList(UserContext.getUserId(), planDate, status, category, quadrant, goalId));
    }
    @GetMapping("{taskId}")
    public Result<StudyTask> getTaskById(@PathVariable Long taskId){
        return Result.ok(taskService.getTaskById(UserContext.getUserId(), taskId));
    }

    @PutMapping("{taskId}")
    public Result<StudyTask> updateTask(@PathVariable Long taskId, @Valid @RequestBody TaskRequest taskRequest) {
        return Result.ok(taskService.updateTask(UserContext.getUserId(), taskId, taskRequest));
    }

    @PatchMapping("{taskId}/status")
    public Result<StudyTask> updateTaskStatus(@PathVariable Long taskId,
                                              @Valid @RequestBody UpdateTaskStatusRequest req) {
        return Result.ok(taskService.updateTaskStatus(UserContext.getUserId(), taskId, req.getStatus()));
    }

    @DeleteMapping("/{taskId}")
    public Result<Void> deleteTask(@PathVariable Long taskId) {
        taskService.deleteTask(UserContext.getUserId(), taskId);
        return Result.ok();
    }


}
