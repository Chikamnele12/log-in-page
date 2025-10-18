package com.example.my.login.page.service;


import com.example.my.login.page.model.dto.LoginRequest;
import com.example.my.login.page.model.dto.SignupRequest;
import com.example.my.login.page.model.dto.UserResponse;

public interface UserService {
    UserResponse registerUser(SignupRequest request);
    UserResponse loginUser(LoginRequest request);

    UserResponse verifyOtp(String email, String otp);
}
