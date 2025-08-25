package com.kamvithy.model;

/**
 * Event status enumeration
 * Defines the different states an event can be in
 */
public enum EventStatus {
    /**
     * Event is scheduled and accepting registrations
     */
    ACTIVE,
    
    /**
     * Event is open for registration
     */
    OPEN,
    
    /**
     * Event registration is closed but event hasn't started
     */
    CLOSED,
    
    /**
     * Event is full (max participants reached)
     */
    FULL,
    
    /**
     * Event is currently ongoing
     */
    IN_PROGRESS,
    
    /**
     * Event has been completed
     */
    COMPLETED,
    
    /**
     * Event has been cancelled
     */
    CANCELLED,
    
    /**
     * Event is in draft state (not published yet)
     */
    DRAFT
}
