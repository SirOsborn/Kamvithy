package com.kamvithy.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.kamvithy.model.Role;
import com.kamvithy.repository.EventRepository;
import com.kamvithy.repository.RegistrationRepository;
import com.kamvithy.repository.UserRepository;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;

    public AdminController(UserRepository userRepository,
                           EventRepository eventRepository,
                           RegistrationRepository registrationRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("admins", userRepository.countByRole(Role.ADMIN));
        model.addAttribute("organizers", userRepository.countByRole(Role.ORGANIZER));
        model.addAttribute("verifiedUsers", userRepository.countByVerified(true));
        model.addAttribute("totalEvents", eventRepository.count());
        model.addAttribute("totalRegistrations", registrationRepository.count());
        return "admin/dashboard";
    }
}
