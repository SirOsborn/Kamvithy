package com.kamvithy.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.kamvithy.model.Event;
import com.kamvithy.model.EventStatus;
import com.kamvithy.model.EventType;
import com.kamvithy.service.EventService;
import com.kamvithy.service.UserService;

@Controller
public class HomeController {

    @Autowired
    private EventService eventService;
    
    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String home(Model model) {
        // Get featured events (upcoming events with status OPEN, limited to 6)
        List<Event> featuredEvents = eventService.findUpcomingEvents(6);
        model.addAttribute("featuredEvents", featuredEvents);
        
        // Add statistics for home page
        model.addAttribute("totalEvents", eventService.countAllEvents());
        model.addAttribute("totalUsers", userService.countAllUsers());
        model.addAttribute("totalOrganizers", userService.countOrganizers());
        model.addAttribute("totalRegistrations", eventService.countAllRegistrations());
        
        return "home";
    }

    @GetMapping("/events")
    public String events(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String startDate,
            Model model) {
        
        List<Event> events;
        
        // Apply filters if provided
        if (search != null || type != null || location != null || startDate != null) {
            // For now, use basic filtering. In production, implement proper search service
            events = eventService.findAll();
            
            // Filter by search term
            if (search != null && !search.trim().isEmpty()) {
                final String searchTerm = search.toLowerCase().trim();
                events = events.stream()
                    .filter(event -> 
                        event.getTitle().toLowerCase().contains(searchTerm) ||
                        event.getDescription().toLowerCase().contains(searchTerm) ||
                        event.getLocation().toLowerCase().contains(searchTerm)
                    ).toList();
            }
            
            // Filter by type
            if (type != null && !type.isEmpty()) {
                try {
                    EventType eventType = EventType.valueOf(type);
                    events = events.stream()
                        .filter(event -> event.getType() == eventType)
                        .toList();
                } catch (IllegalArgumentException e) {
                    // Invalid type, ignore filter
                }
            }
            
            // Filter by location
            if (location != null && !location.trim().isEmpty()) {
                final String locationTerm = location.toLowerCase().trim();
                events = events.stream()
                    .filter(event -> event.getLocation().toLowerCase().contains(locationTerm))
                    .toList();
            }
            
            // Filter by start date
            if (startDate != null && !startDate.isEmpty()) {
                try {
                    LocalDateTime filterDate = LocalDateTime.parse(startDate + "T00:00:00");
                    events = events.stream()
                        .filter(event -> event.getStartTime().toLocalDate().isEqual(filterDate.toLocalDate()) ||
                                       event.getStartTime().toLocalDate().isAfter(filterDate.toLocalDate()))
                        .toList();
                } catch (Exception e) {
                    // Invalid date format, ignore filter
                }
            }
        } else {
            // No filters, show all upcoming events
            events = eventService.findUpcomingEvents();
        }
        
        model.addAttribute("events", events);
        
        // Preserve search parameters
        model.addAttribute("param", Map.of(
            "search", search != null ? search : "",
            "type", type != null ? type : "",
            "location", location != null ? location : "",
            "startDate", startDate != null ? startDate : ""
        ));
        
        return "events";
    }

    @GetMapping("/events/{id}")
    public String eventDetails(@PathVariable Long id, Model model) {
        Event event = eventService.getEventByIdSingle(id);
        if (event == null) {
            return "redirect:/events";
        }
        
        model.addAttribute("event", event);
        
        // Check if current user is registered (if authenticated)
        // This would need authentication context
        model.addAttribute("userRegistered", false);
        
        // Get related events (same type, excluding current event)
        List<Event> relatedEvents = eventService.findByType(event.getType())
            .stream()
            .filter(e -> !e.getId().equals(id) && e.getStatus() == EventStatus.OPEN)
            .limit(3)
            .toList();
        model.addAttribute("relatedEvents", relatedEvents);
        
        return "event-details";
    }

    @GetMapping("/about")
    public String about(Model model) {
        // Add same statistics as home page
        model.addAttribute("totalEvents", eventService.countAllEvents());
        model.addAttribute("totalUsers", userService.countAllUsers());
        model.addAttribute("totalOrganizers", userService.countOrganizers());
        model.addAttribute("totalRegistrations", eventService.countAllRegistrations());
        
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
}
