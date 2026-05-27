package com.fpt.repository;

import com.fpt.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
     
    // Crucial for the login process
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUserName(String userName);
    
    // Optional: Find all active users
    Iterable<User> findByIsActive(String isActive);
}