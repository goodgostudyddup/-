package com.example.backend.controller;

import com.example.backend.common.Result;
import com.example.backend.dto.LoginRequest;
import com.example.backend.dto.LoginResponse;
import com.example.backend.dto.RegisterRequest;
import com.example.backend.security.LoginUser;
import com.example.backend.security.UserContext;
import com.example.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest reg){
        authService.register(reg);
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest reg){
        return Result.ok(authService.login(reg));
    }

    @GetMapping("/me")
    public Result<LoginUser> me(){
        return Result.ok(UserContext.getCurrentUser());
    }
}
