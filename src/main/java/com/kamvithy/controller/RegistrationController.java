package com.kamvithy.controller;

import com.kamvithy.model.Event;
import com.kamvithy.model.Registration;
import com.kamvithy.model.User;
import com.kamvithy.service.EventService;
import com.kamvithy.service.RegistrationService;
import com.kamvithy.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/api/events")
public class RegistrationController {

    private final RegistrationService registrationService;
    private final EventService eventService;
    private final UserService userService;

    @Autowired
    public RegistrationController(RegistrationService registrationService, EventService eventService, UserService userService) {
        this.registrationService = registrationService;
        this.eventService = eventService;
        this.userService = userService;
    }

    private ResponseEntity<Map<String, Object>> ok(Object payload) {
        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("data", payload);
        return ResponseEntity.ok(res);
    }

    private ResponseEntity<Map<String, Object>> fail(String message) {
        Map<String, Object> res = new HashMap<>();
        res.put("success", false);
        res.put("message", message);
        return ResponseEntity.badRequest().body(res);
    }

    @PostMapping("/{eventId}/register")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> register(@PathVariable Long eventId, @RequestParam(required = false) String notes) {
        try {
            Optional<Event> eventOpt = eventService.getEventById(eventId);
            if (eventOpt.isEmpty()) {
                return fail("Event not found");
            }

            // Use authenticated user
            var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated() || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
                return ResponseEntity.status(401).body(Map.of("success", false, "message", "Unauthorized"));
            }
            User currentUser = (User) auth.getPrincipal();

            Registration reg = registrationService.registerForEvent(currentUser, eventOpt.get(), notes);
            return ok(Map.of(
                    "registrationId", reg.getId(),
                    "status", reg.getStatus().name()
            ));
        } catch (RuntimeException ex) {
            return fail(ex.getMessage());
        }
    }

    @PostMapping("/registrations/{registrationId}/cancel")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> cancel(@PathVariable Long registrationId) {
        try {
            registrationService.cancelRegistration(registrationId);
            return ok("cancelled");
        } catch (RuntimeException ex) {
            return fail(ex.getMessage());
        }
    }

    @PostMapping("/registrations/{registrationId}/confirm")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> confirm(@PathVariable Long registrationId) {
        try {
            Registration reg = registrationService.confirmRegistration(registrationId);
            return ok(Map.of("status", reg.getStatus().name()));
        } catch (RuntimeException ex) {
            return fail(ex.getMessage());
        }
    }
}
