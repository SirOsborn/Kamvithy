package com.kamvithy.model;

/**
 * User role enumeration for access control
 * Defines the different types of users in the Kamvithy platform
 */
public enum Role {
    /**
     * Regular user who can view and register for events
     */
    USER,
    
    /**
     * System administrator with full access
     */
    ADMIN,
    
    /**
     * Event organizer who can create and manage events
     */
    ORGANIZER
}
