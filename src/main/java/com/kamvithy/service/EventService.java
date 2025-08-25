package com.kamvithy.service;

import com.kamvithy.model.Event;
import com.kamvithy.model.EventStatus;
import com.kamvithy.model.EventType;
import com.kamvithy.model.User;
import com.kamvithy.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for Event-related business logic
 * Handles event creation, management, and retrieval
 */
@Service
@Transactional
public class EventService {
    
    private final EventRepository eventRepository;
    
    @Autowired
    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }
    
    /**
     * Create a new event
     */
    public Event createEvent(Event event) {
        // Set creation time
        event.setCreatedAt(LocalDateTime.now());
        
        // Set default status if not provided
        if (event.getStatus() == null) {
            event.setStatus(EventStatus.DRAFT);
        }
        
        // Validate dates
        if (event.getStartTime().isAfter(event.getEndTime())) {
            throw new RuntimeException("Start time cannot be after end time");
        }

        if (event.getStartTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Event start time cannot be in the past");
        }        return eventRepository.save(event);
    }
    
    /**
     * Update an existing event
     */
    public Event updateEvent(Event event) {
        Event existingEvent = eventRepository.findById(event.getId())
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        // Only allow updates if event is not completed or cancelled
        if (existingEvent.getStatus() == EventStatus.COMPLETED || 
            existingEvent.getStatus() == EventStatus.CANCELLED) {
            throw new RuntimeException("Cannot update completed or cancelled events");
        }
        
        event.setUpdatedAt(LocalDateTime.now());
        return eventRepository.save(event);
    }
    
    /**
     * Get event by ID
     */
    public Optional<Event> findById(Long id) {
        return eventRepository.findById(id);
    }
    
    /**
     * Get all events
     */
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }
    
    /**
     * Get upcoming events
     */
    public List<Event> getUpcomingEvents() {
        return eventRepository.findUpcomingEvents(LocalDateTime.now(), EventStatus.ACTIVE);
    }
    
    /**
     * Get upcoming events with pagination
     */
    public Page<Event> getUpcomingEvents(Pageable pageable) {
        List<Event> events = eventRepository.findUpcomingEvents(LocalDateTime.now(), EventStatus.ACTIVE);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), events.size());
        return new PageImpl<>(events.subList(start, end), pageable, events.size());
    }
    
    /**
     * Get events by organizer
     */
    public List<Event> getEventsByOrganizer(Long organizerId) {
        return eventRepository.findByOrganizerId(organizerId);
    }
    
    /**
     * Get events by status
     */
    public List<Event> getEventsByStatus(EventStatus status) {
        return eventRepository.findByStatus(status);
    }
    
    /**
     * Get events by type
     */
    public List<Event> getEventsByType(EventType type) {
        return eventRepository.findByType(type);
    }
    
    /**
     * Search events by title
     */
    public List<Event> searchEventsByTitle(String keyword) {
        return eventRepository.findByTitleContaining(keyword, EventStatus.ACTIVE);
    }
    
    /**
     * Search events by location
     */
    public List<Event> searchEventsByLocation(String location) {
        return eventRepository.findByLocationContaining(location, EventStatus.ACTIVE);
    }
    
    /**
     * Get events within date range
     */
    public List<Event> getEventsBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        return eventRepository.findEventsBetweenDates(startDate, endDate);
    }
    
    /**
     * Get available events (not full)
     */
    public List<Event> getAvailableEvents() {
        return eventRepository.findAvailableEvents(LocalDateTime.now(), EventStatus.ACTIVE);
    }
    
    /**
     * Get popular events
     */
    public List<Event> getPopularEvents() {
        return eventRepository.findPopularEvents(EventStatus.ACTIVE);
    }
    
    /**
     * Get popular events with pagination
     */
    public Page<Event> getPopularEvents(Pageable pageable) {
        List<Event> events = eventRepository.findPopularEvents(EventStatus.ACTIVE);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), events.size());
        return new PageImpl<>(events.subList(start, end), pageable, events.size());
    }
    
    /**
     * Get event by ID
     */
    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }
    
    /**
     * Search events by keyword and location
     */
    public Page<Event> searchEvents(String keyword, EventStatus status, Pageable pageable) {
        List<Event> events = eventRepository.findByTitleContaining(keyword, status);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), events.size());
        return new PageImpl<>(events.subList(start, end), pageable, events.size());
    }
    
    /**
     * Get events by location with pagination
     */
    public Page<Event> getEventsByLocation(String location, EventStatus status, Pageable pageable) {
        List<Event> events = eventRepository.findByLocationContaining(location, status);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), events.size());
        return new PageImpl<>(events.subList(start, end), pageable, events.size());
    }
    
    /**
     * Publish event (change from draft to active)
     */
    public Event publishEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        if (event.getStatus() != EventStatus.DRAFT) {
            throw new RuntimeException("Only draft events can be published");
        }
        
        event.setStatus(EventStatus.ACTIVE);
        event.setUpdatedAt(LocalDateTime.now());
        return eventRepository.save(event);
    }
    
    /**
     * Cancel event
     */
    public Event cancelEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        if (event.getStatus() == EventStatus.COMPLETED) {
            throw new RuntimeException("Cannot cancel completed events");
        }
        
        event.setStatus(EventStatus.CANCELLED);
        event.setUpdatedAt(LocalDateTime.now());
        return eventRepository.save(event);
    }
    
    /**
     * Mark event as completed
     */
    public Event completeEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        event.setStatus(EventStatus.COMPLETED);
        event.setUpdatedAt(LocalDateTime.now());
        return eventRepository.save(event);
    }
    
    /**
     * Check if event has available spots
     */
    public boolean hasAvailableSpots(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        return event.getMaxParticipants() == null || 
               event.getCurrentParticipants() < event.getMaxParticipants();
    }
    
    /**
     * Get current participant count for an event
     */
    public int getCurrentParticipantCount(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        return event.getCurrentParticipants();
    }
    
    /**
     * Check if registration is open for an event
     */
    public boolean isRegistrationOpen(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        return event.isRegistrationOpen();
    }
    
    /**
     * Get event statistics
     */
    public long getEventCount() {
        return eventRepository.count();
    }
    
    /**
     * Get count by status
     */
    public long getCountByStatus(EventStatus status) {
        return eventRepository.countByStatus(status);
    }
    
    /**
     * Get count by organizer
     */
    public long getCountByOrganizer(Long organizerId) {
        return eventRepository.countByOrganizerId(organizerId);
    }
    
    /**
     * Delete event
     */
    public void deleteEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        if (event.getStatus() == EventStatus.ACTIVE && event.getCurrentParticipants() > 0) {
            throw new RuntimeException("Cannot delete active events with registrations");
        }
        
        eventRepository.deleteById(eventId);
    }
    
    /**
     * Get events ending soon (for notifications)
     */
    public List<Event> getEventsEndingSoon(int hoursFromNow) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderTime = now.plusHours(hoursFromNow);
        return eventRepository.findEventsEndingSoon(now, reminderTime, EventStatus.ACTIVE);
    }
    
    /**
     * Get recently created events
     */
    public List<Event> getRecentlyCreated(int limit) {
    return eventRepository.findRecentlyCreated(EventStatus.ACTIVE)
        .stream()
        .limit(limit)
        .toList();
    }
    
    // Methods for HomeController compatibility
    
    /**
     * Find all events
     */
    public List<Event> findAll() {
        return eventRepository.findAll();
    }
    
    /**
     * Find event by ID (returns Event, not Optional) - New method name to avoid conflict
     */
    public Event getEventByIdSingle(Long id) {
        return eventRepository.findById(id).orElse(null);
    }
    
    /**
     * Find upcoming events with limit
     */
    public List<Event> findUpcomingEvents(int limit) {
        List<Event> upcomingEvents = eventRepository.findUpcomingEvents(LocalDateTime.now(), EventStatus.OPEN);
        return upcomingEvents.stream().limit(limit).toList();
    }
    
    /**
     * Find upcoming events (no limit)
     */
    public List<Event> findUpcomingEvents() {
        return eventRepository.findUpcomingEvents(LocalDateTime.now(), EventStatus.OPEN);
    }
    
    /**
     * Find events by type
     */
    public List<Event> findByType(EventType type) {
        return eventRepository.findByType(type);
    }
    
    /**
     * Count all events
     */
    public long countAllEvents() {
        return eventRepository.count();
    }
    
    /**
     * Count all registrations
     */
    public long countAllRegistrations() {
        // Sum up all current participants from all events
        return eventRepository.findAll().stream()
            .mapToLong(Event::getCurrentParticipants)
            .sum();
    }
}
