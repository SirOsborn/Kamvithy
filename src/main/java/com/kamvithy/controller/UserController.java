package com.kamvithy.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.kamvithy.model.Registration;
import com.kamvithy.model.RegistrationStatus;
import com.kamvithy.model.User;
import com.kamvithy.service.RegistrationService;
import com.kamvithy.service.UserService;

@Controller
public class UserController {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("title", "Dashboard");
        model.addAttribute("currentUser", user);

        List<Registration> all = registrationService.getUserRegistrations(user.getId());
        LocalDateTime now = LocalDateTime.now();
        List<Registration> upcoming = all.stream()
            .filter(r -> r.getEvent() != null && r.getEvent().getStartTime().isAfter(now))
            .filter(r -> r.getStatus() == RegistrationStatus.CONFIRMED || r.getStatus() == RegistrationStatus.WAITLISTED)
            .collect(Collectors.toList());
        List<Registration> past = all.stream()
            .filter(r -> r.getEvent() != null && (r.getEvent().getEndTime() != null ? r.getEvent().getEndTime().isBefore(now) : r.getEvent().getStartTime().isBefore(now)))
            .collect(Collectors.toList());

        model.addAttribute("upcomingRegistrations", upcoming);
        model.addAttribute("pastRegistrations", past);
        model.addAttribute("stats", java.util.Map.of(
            "totalRegistrations", all.size(),
            "upcomingCount", upcoming.size(),
            "pastCount", past.size()
        ));

        return "dashboard";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("title", "Profile");
        model.addAttribute("currentUser", user);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal User user,
                                @RequestParam String fullName,
                                @RequestParam(required = false) String phoneNumber,
                                Model model) {
        userService.updateProfile(user.getId(), fullName, phoneNumber);
        // Reload user info
        model.addAttribute("currentUser", userService.getUserById(user.getId()).orElse(user));
        model.addAttribute("message", "Profile updated successfully.");
        model.addAttribute("title", "Profile");
        return "profile";
    }
}
