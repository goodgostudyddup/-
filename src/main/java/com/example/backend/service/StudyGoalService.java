package com.example.backend.service;

import com.example.backend.mapper.StudyGoalMapper;
import com.example.backend.mapper.StudyTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudyGoalService {
    private final StudyTaskMapper studyTaskMapper;
    private StudyGoalMapper studyGoalMapper;

    public void createTask(){

    }

}
