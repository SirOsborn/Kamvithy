package com.kamvithy.service;

import com.kamvithy.model.Registration;
import com.kamvithy.model.RegistrationStatus;
import com.kamvithy.model.User;
import com.kamvithy.model.Event;
import com.kamvithy.repository.RegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for Registration-related business logic
 * Handles event registration, cancellation, and management
 */
@Service
@Transactional
public class RegistrationService {
    
    private final RegistrationRepository registrationRepository;
    private final EventService eventService;
    
    @Autowired
    public RegistrationService(RegistrationRepository registrationRepository, EventService eventService) {
        this.registrationRepository = registrationRepository;
        this.eventService = eventService;
    }
    
    /**
     * Register user for an event
     */
    public Registration registerForEvent(User user, Event event, String notes) {
        // Check if user is already registered
        if (registrationRepository.existsByUserIdAndEventId(user.getId(), event.getId())) {
            throw new RuntimeException("User is already registered for this event");
        }
        
        // Check if registration is open
        if (!event.isRegistrationOpen()) {
            throw new RuntimeException("Registration is not open for this event");
        }
        
        Registration registration = new Registration();
        registration.setUser(user);
        registration.setEvent(event);
        registration.setNotes(notes);
        registration.setRegisteredAt(LocalDateTime.now());
        
        // Determine initial status based on availability
        if (eventService.hasAvailableSpots(event.getId())) {
            registration.setStatus(RegistrationStatus.CONFIRMED);
        } else {
            registration.setStatus(RegistrationStatus.WAITLISTED);
        }
        
        return registrationRepository.save(registration);
    }
    
    /**
     * Cancel registration
     */
    public void cancelRegistration(Long registrationId) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        if (registration.getStatus() == RegistrationStatus.CANCELLED) {
            throw new RuntimeException("Registration is already cancelled");
        }
        
        registration.setStatus(RegistrationStatus.CANCELLED);
        registrationRepository.save(registration);
        
        // If this was a confirmed registration, check waitlist
        if (registration.getStatus() == RegistrationStatus.CONFIRMED) {
            promoteFromWaitlist(registration.getEvent().getId());
        }
    }
    
    /**
     * Confirm registration (for admin/organizer)
     */
    public Registration confirmRegistration(Long registrationId) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        if (registration.getStatus() == RegistrationStatus.CONFIRMED) {
            throw new RuntimeException("Registration is already confirmed");
        }
        
        if (!eventService.hasAvailableSpots(registration.getEvent().getId())) {
            throw new RuntimeException("No available spots for this event");
        }
        
        registration.setStatus(RegistrationStatus.CONFIRMED);
        return registrationRepository.save(registration);
    }
    
    /**
     * Mark attendee as present
     */
    public Registration markAsAttended(Long registrationId) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        registration.setStatus(RegistrationStatus.ATTENDED);
        return registrationRepository.save(registration);
    }
    
    /**
     * Mark attendee as no-show
     */
    public Registration markAsNoShow(Long registrationId) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        registration.setStatus(RegistrationStatus.NO_SHOW);
        return registrationRepository.save(registration);
    }
    
    /**
     * Get registration by ID
     */
    public Optional<Registration> findById(Long id) {
        return registrationRepository.findById(id);
    }
    
    /**
     * Get user's registration for specific event
     */
    public Optional<Registration> findUserRegistration(Long userId, Long eventId) {
        return registrationRepository.findByUserIdAndEventId(userId, eventId);
    }
    
    /**
     * Get all registrations for an event
     */
    public List<Registration> getEventRegistrations(Long eventId) {
        return registrationRepository.findByEventId(eventId);
    }
    
    /**
     * Get all registrations for a user
     */
    public List<Registration> getUserRegistrations(Long userId) {
        return registrationRepository.findByUserId(userId);
    }
    
    /**
     * Get confirmed registrations for an event
     */
    public List<Registration> getConfirmedRegistrations(Long eventId) {
        return registrationRepository.findByEventIdAndStatus(eventId, RegistrationStatus.CONFIRMED);
    }
    
    /**
     * Get waitlisted registrations for an event
     */
    public List<Registration> getWaitlistedRegistrations(Long eventId) {
        return registrationRepository.findWaitlistedByEventId(eventId);
    }
    
    /**
     * Get user's upcoming registrations
     */
    public List<Registration> getUserUpcomingRegistrations(Long userId) {
        return registrationRepository.findUpcomingUserRegistrations(userId, LocalDateTime.now());
    }
    
    /**
     * Check if user is registered for event
     */
    public boolean isUserRegistered(Long userId, Long eventId) {
        return registrationRepository.existsByUserIdAndEventId(userId, eventId);
    }
    
    /**
     * Get registration count for event
     */
    public long getRegistrationCount(Long eventId) {
        return registrationRepository.countByEventId(eventId);
    }
    
    /**
     * Get confirmed registration count for event
     */
    public long getConfirmedRegistrationCount(Long eventId) {
        return registrationRepository.countByEventIdAndStatus(eventId, RegistrationStatus.CONFIRMED);
    }
    
    /**
     * Promote first person from waitlist to confirmed
     */
    private void promoteFromWaitlist(Long eventId) {
        List<Registration> waitlisted = getWaitlistedRegistrations(eventId);
        if (!waitlisted.isEmpty() && eventService.hasAvailableSpots(eventId)) {
            Registration firstInLine = waitlisted.get(0);
            firstInLine.setStatus(RegistrationStatus.CONFIRMED);
            registrationRepository.save(firstInLine);
        }
    }
    
    /**
     * Get recent registrations
     */
    public List<Registration> getRecentRegistrations() {
        return registrationRepository.findRecentRegistrations();
    }
    
    /**
     * Get registrations within date range
     */
    public List<Registration> getRegistrationsBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        return registrationRepository.findRegistrationsBetweenDates(startDate, endDate);
    }
    
    /**
     * Get registrations for organizer's events
     */
    public List<Registration> getOrganizerRegistrations(Long organizerId) {
        return registrationRepository.findByEventOrganizerId(organizerId);
    }
    
    /**
     * Get user registration statistics
     */
    public long getUserRegistrationCount(Long userId) {
        return registrationRepository.countByUserId(userId);
    }
}
