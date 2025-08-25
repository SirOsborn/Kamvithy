package com.kamvithy.repository;

import com.kamvithy.model.Event;
import com.kamvithy.model.EventStatus;
import com.kamvithy.model.EventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Event entity operations
 * Provides CRUD operations and custom queries for event management
 */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    
    /**
     * Find events by status
     * Used for filtering events by their current status
     */
    List<Event> findByStatus(EventStatus status);
    
    /**
     * Find events by type
     * Used for filtering events by category
     */
    List<Event> findByType(EventType type);
    
    /**
     * Find events by organizer
     * Used for organizer dashboard
     */
    List<Event> findByOrganizerId(Long organizerId);
    
    /**
     * Find upcoming events
     * Used for main event listing
     */
    @Query("SELECT e FROM Event e WHERE e.startTime > :now AND e.status = :status ORDER BY e.startTime ASC")
    List<Event> findUpcomingEvents(@Param("now") LocalDateTime now, @Param("status") EventStatus status);
    
    /**
     * Find events within date range
     * Used for calendar view and date filtering
     */
    @Query("SELECT e FROM Event e WHERE e.startTime BETWEEN :startDate AND :endDate ORDER BY e.startTime ASC")
    List<Event> findEventsBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * Find events by title containing keyword
     * Used for search functionality
     */
    @Query("SELECT e FROM Event e WHERE LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')) AND e.status = :status")
    List<Event> findByTitleContaining(@Param("keyword") String keyword, @Param("status") EventStatus status);
    
    /**
     * Find events by location containing keyword
     * Used for location-based search
     */
    @Query("SELECT e FROM Event e WHERE LOWER(e.location) LIKE LOWER(CONCAT('%', :location, '%')) AND e.status = :status")
    List<Event> findByLocationContaining(@Param("location") String location, @Param("status") EventStatus status);
    
    /**
     * Find available events (not full)
     * Used for registration availability
     */
    @Query("SELECT e FROM Event e WHERE (e.maxParticipants IS NULL OR SIZE(e.registrations) < e.maxParticipants) AND e.status = :status AND e.startTime > :now")
    List<Event> findAvailableEvents(@Param("now") LocalDateTime now, @Param("status") EventStatus status);
    
    /**
     * Find popular events (most registered)
     * Used for featured events section
     */
    @Query("SELECT e FROM Event e WHERE e.status = :status ORDER BY SIZE(e.registrations) DESC")
    List<Event> findPopularEvents(@Param("status") EventStatus status);
    
    /**
     * Count events by status
     * Used for dashboard statistics
     */
    long countByStatus(EventStatus status);
    
    /**
     * Count events by organizer
     * Used for organizer statistics
     */
    long countByOrganizerId(Long organizerId);
    
    /**
     * Find events ending soon (for notifications)
     * Used for reminder system
     */
    @Query("SELECT e FROM Event e WHERE e.endTime BETWEEN :now AND :reminderTime AND e.status = :status")
    List<Event> findEventsEndingSoon(@Param("now") LocalDateTime now, @Param("reminderTime") LocalDateTime reminderTime, @Param("status") EventStatus status);
    
    /**
     * Find recently created events
     * Used for admin dashboard and "new events" section
     */
    @Query("SELECT e FROM Event e WHERE e.status = :status ORDER BY e.createdAt DESC")
    List<Event> findRecentlyCreated(@Param("status") EventStatus status);
}
