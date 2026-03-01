package com.business.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.business.entities.Admin;

public interface AdminRepository extends JpaRepository<Admin, Integer> {
    
    // Find admin by email (for login)
    Admin findByAdminEmail(String email);
    
    // Check if email exists
    boolean existsByAdminEmail(String email);
}