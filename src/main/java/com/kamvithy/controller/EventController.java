package com.kamvithy.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.kamvithy.model.Event;
import com.kamvithy.service.EventService;
import com.kamvithy.service.StorageService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/organizer")
public class EventController {

    private final EventService eventService;
    private final StorageService storageService;

    @Autowired
    public EventController(EventService eventService, StorageService storageService) {
        this.eventService = eventService;
        this.storageService = storageService;
    }

    @GetMapping("/events")
    public String listMyEvents(@AuthenticationPrincipal com.kamvithy.model.User user, Model model) {
        // Simple filter by organizer; if service lacks a dedicated method, filter in-memory
        List<Event> events = eventService.findAll().stream()
            .filter(e -> e.getOrganizer() != null && user != null && e.getOrganizer().getId() != null && e.getOrganizer().getId().equals(user.getId()))
            .toList();
        model.addAttribute("events", events);
        return "organizer/events";
    }

    @GetMapping("/events/new")
    public String newEvent(Model model) {
        model.addAttribute("event", new Event());
        return "event-form";
    }

    @PostMapping("/events")
    public String createEvent(@Valid @ModelAttribute("event") Event event,
                              BindingResult bindingResult,
                              @RequestParam(value = "coverImage", required = false) MultipartFile coverImage,
                              Model model) {
        if (bindingResult.hasErrors()) {
            return "event-form";
        }
        try {
            if (coverImage != null && !coverImage.isEmpty()) {
                String url = storageService.store(coverImage);
                event.setCoverImageUrl(url);
                event.setCoverImageName(coverImage.getOriginalFilename());
            }
            eventService.createEvent(event);
            model.addAttribute("message", "Event created successfully");
            return "redirect:/events";
        } catch (IOException ex) {
            model.addAttribute("error", "Failed to upload cover image");
            return "event-form";
        }
    }
}
