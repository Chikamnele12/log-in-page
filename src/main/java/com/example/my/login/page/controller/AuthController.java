package com.example.my.login.page.controller;

import com.example.my.login.page.model.dto.LoginRequest;
import com.example.my.login.page.model.dto.SignupRequest;
import com.example.my.login.page.model.dto.UserResponse;
import com.example.my.login.page.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signup")
    public UserResponse signup(@RequestBody SignupRequest request) {
        return userService.registerUser(request);
    }

    @PostMapping("/login")
    public UserResponse login(@RequestBody LoginRequest request) {
        return userService.loginUser(request);
    }

    @PostMapping("/verify-otp")
    public UserResponse verifyOtp(@RequestParam String email, @RequestParam String otp) {
        return userService.verifyOtp(email, otp);
    }
}
