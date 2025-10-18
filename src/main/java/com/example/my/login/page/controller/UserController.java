package com.example.my.login.page.controller;

import com.example.my.login.page.model.dto.LoginRequest;
import com.example.my.login.page.model.dto.SignupRequest;
import com.example.my.login.page.model.dto.UserResponse;
import com.example.my.login.page.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 🏠 HOME PAGE
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("message", "Welcome Home 🎉");
        return "home";
    }

    // 📝 SIGN UP
    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("signupRequest", new SignupRequest());
        return "signup";
    }

    @PostMapping("/process-signup")
    public String processSignup(@ModelAttribute SignupRequest request, Model model) {
        UserResponse response = userService.registerUser(request);
        model.addAttribute("message", response.getMessage());

        if (response.getMessage().equals("Registration successful!")) {
            model.addAttribute("email", request.getEmail());
            return "verify-otp";
        }

        return "signup";
    }

    // 🔐 LOGIN
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "login";
    }

    @PostMapping("/process-login")
    public String processLogin(@ModelAttribute LoginRequest request, Model model) {
        UserResponse response = userService.loginUser(request);
        model.addAttribute("message", response.getMessage());

        if (response.getMessage().equals("OTP sent to your email!")) {
            model.addAttribute("email", request.getEmail());
            return "verify-otp";
        }

        return "login";
    }

    // ✅ OTP VERIFICATION
    @GetMapping("/verify-otp")
    public String showOtpForm(@RequestParam(required = false) String email, Model model) {
        model.addAttribute("email", email);
        return "verify-otp";
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String email, @RequestParam String otp, Model model) {
        UserResponse response = userService.verifyOtp(email, otp);
        model.addAttribute("message", response.getMessage());

        if (response.getMessage().equals("Login verified successfully!")) {
            return "home";
        }

        model.addAttribute("email", email);
        return "verify-otp";
    }
}
