package com.example.my.login.page.impl;

import com.example.my.login.page.model.User;
import com.example.my.login.page.model.dto.LoginRequest;
import com.example.my.login.page.model.dto.SignupRequest;
import com.example.my.login.page.model.dto.UserResponse;
import com.example.my.login.page.repository.UserRepository;
import com.example.my.login.page.service.EmailService;
import com.example.my.login.page.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public UserResponse registerUser(SignupRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return new UserResponse("Email already in use!");
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);

        return new UserResponse("Registration successful!");
    }

    @Override
    public UserResponse loginUser(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (user == null) {
            return new UserResponse("User not found!");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return new UserResponse("Invalid credentials!");
        }

        // ✅ Generate OTP and expiry
        String otp = String.valueOf(100000 + new Random().nextInt(900000));
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));

        // ✅ Save to DB
        userRepository.save(user);

        // ✅ Send OTP email
        emailService.sendEmail(
                user.getEmail(),
                "Your Login OTP",
                "Hello " + user.getFullName() + ",\n\nYour OTP code is: " + otp + "\nIt expires in 5 minutes."
        );

        return new UserResponse("OTP sent to your email!");
    }

    @Override
    public UserResponse verifyOtp(String email, String otp) {
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return new UserResponse("User not found!");
        }

        if (user.getOtp() == null || !user.getOtp().equals(otp)) {
            return new UserResponse("Invalid OTP!");
        }

        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            return new UserResponse("OTP expired!");
        }
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        userRepository.save(user);


        return new UserResponse("Login verified successfully!");
    }
}
