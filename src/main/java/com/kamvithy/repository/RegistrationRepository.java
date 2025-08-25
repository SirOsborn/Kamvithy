package com.kamvithy.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.kamvithy.model.Registration;
import com.kamvithy.model.RegistrationStatus;

/**
 * Repository interface for Registration entity operations
 * Provides CRUD operations and custom queries for registration management
 */
@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    
    /**
     * Find registration by user and event
     * Used to check if user is already registered for an event
     */
    Optional<Registration> findByUserIdAndEventId(Long userId, Long eventId);
    
    /**
     * Find all registrations for a specific event
     * Used for event management and attendee lists
     */
    List<Registration> findByEventId(Long eventId);
    
    /**
     * Find all registrations for a specific user
     * Used for user dashboard and registration history
     */
    List<Registration> findByUserId(Long userId);
    
    /**
     * Find registrations by status
     * Used for status-based filtering
     */
    List<Registration> findByStatus(RegistrationStatus status);
    
    /**
     * Find registrations by event and status
     * Used for event-specific status filtering
     */
    List<Registration> findByEventIdAndStatus(Long eventId, RegistrationStatus status);
    
    /**
     * Count registrations for an event
     * Used to check current attendee count
     */
    long countByEventId(Long eventId);
    
    /**
     * Count confirmed registrations for an event
     * Used to check confirmed attendee count
     */
    @Query("SELECT COUNT(r) FROM Registration r WHERE r.event.id = :eventId AND r.status = :status")
    long countByEventIdAndStatus(@Param("eventId") Long eventId, @Param("status") RegistrationStatus status);
    
    /**
     * Check if user is registered for event
     * Used for registration validation
     */
    boolean existsByUserIdAndEventId(Long userId, Long eventId);
    
    /**
     * Find recent registrations
     * Used for dashboard and activity feeds
     */
    @Query("SELECT r FROM Registration r ORDER BY r.registeredAt DESC")
    List<Registration> findRecentRegistrations();
    
    /**
     * Find registrations within date range
     * Used for reporting and analytics
     */
    @Query("SELECT r FROM Registration r WHERE r.registeredAt BETWEEN :startDate AND :endDate")
    List<Registration> findRegistrationsBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * Find registrations for events of a specific organizer
     * Used for organizer analytics
     */
    @Query("SELECT r FROM Registration r WHERE r.event.organizer.id = :organizerId")
    List<Registration> findByEventOrganizerId(@Param("organizerId") Long organizerId);
    
    /**
     * Find waitlisted registrations for an event
     * Used for managing waiting lists
     */
    @Query("SELECT r FROM Registration r WHERE r.event.id = :eventId AND r.status = com.kamvithy.model.RegistrationStatus.WAITLISTED ORDER BY r.registeredAt ASC")
    List<Registration> findWaitlistedByEventId(@Param("eventId") Long eventId);
    
    /**
     * Count registrations by user
     * Used for user statistics
     */
    long countByUserId(Long userId);
    
    /**
     * Find user's upcoming event registrations
     * Used for user dashboard
     */
    @Query("SELECT r FROM Registration r WHERE r.user.id = :userId AND r.event.startTime > :now AND r.status IN (com.kamvithy.model.RegistrationStatus.CONFIRMED, com.kamvithy.model.RegistrationStatus.PENDING) ORDER BY r.event.startTime ASC")
    List<Registration> findUpcomingUserRegistrations(@Param("userId") Long userId, @Param("now") LocalDateTime now);
}
