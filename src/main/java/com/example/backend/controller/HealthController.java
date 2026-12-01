package com.example.backend.controller;

import com.example.backend.common.Result;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping("/ok")
    public Result<String> ok() {
        return Result.ok("ok");
    }

    @GetMapping("/fail")
    public Result<String> fail() {
        return Result.fail("fail");
    }
}
