package com.kamvithy.model;

/**
 * Registration status enumeration
 * Defines the different states a registration can be in
 */
public enum RegistrationStatus {
    /**
     * Registration is submitted but pending approval
     */
    PENDING,
    
    /**
     * Registration is confirmed and active
     */
    CONFIRMED,
    
    /**
     * Registration has been cancelled
     */
    CANCELLED,
    
    /**
     * User is on waiting list (event is full)
     */
    WAITLISTED,
    
    /**
     * User attended the event
     */
    ATTENDED,
    
    /**
     * User did not attend the event
     */
    NO_SHOW
}
