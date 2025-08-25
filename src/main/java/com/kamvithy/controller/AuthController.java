package com.kamvithy.controller;

import com.kamvithy.model.User;
import com.kamvithy.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
                           BindingResult bindingResult,
                           @RequestParam(name = "confirmPassword", required = false) String confirmPassword,
                           Model model) {
        if (confirmPassword != null && !confirmPassword.equals(user.getPassword())) {
            bindingResult.rejectValue("password", "mismatch", "Passwords do not match");
        }
        if (userService.existsByEmail(user.getEmail())) {
            bindingResult.rejectValue("email", "exists", "Email already registered");
        }
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userService.registerUser(user);
        model.addAttribute("message", "Registration successful. Please login.");
        return "auth/login";
    }
}

