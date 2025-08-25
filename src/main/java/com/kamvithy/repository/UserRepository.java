package com.kamvithy.repository;

import com.kamvithy.model.User;
import com.kamvithy.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

/**
 * Repository interface for User entity operations
 * Provides CRUD operations and custom queries for user management
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by email (used as username for authentication)
     * Used for authentication and checking email uniqueness
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check if email exists
     * Used for registration validation
     */
    boolean existsByEmail(String email);
    
    /**
     * Find users by role
     * Used for admin operations and user management
     */
    List<User> findByRole(Role role);

    /**
     * Count users by role
     * Used for statistics
     */
    long countByRole(Role role);

    /**
     * Count users by verified status
     * Used for statistics
     */
    long countByVerified(boolean verified);
}
