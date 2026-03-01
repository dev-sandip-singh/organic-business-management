package com.business.entities;

// JPA (Java Persistence API) annotations import kar rahe hain
// Yeh annotations entity class ko database table se map karne ke liye use hote hain
import jakarta.persistence.*;

// @Entity annotation batata hai ki yeh class JPA entity hai
// Iska matlab yeh class database table se map hogi
@Entity
// @Table annotation specifies table details in database
// @Table(name = "admin") means is entity ko database mein "admin" table se map karo
@Table(name = "admin")
public class Admin {

    // ========== PRIMARY KEY ==========
    // @Id annotation batata hai ki yeh field primary key hai
    // Primary key uniquely identifies each record in table
    @Id
    
    // @GeneratedValue automatically generate karta hai primary key ki value
    // strategy = GenerationType.IDENTITY means database ka auto-increment feature use hoga
    // MySQL ki AUTO_INCREMENT column ki tarah
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    
    // adminId - Admin ki unique identifier
    // Integer type use kiya gaya hai (Wrapper class)
    private Integer adminId;

    // ========== ADMIN NAME ==========
    // @Column specifies column details in database table
    // nullable = false means yeh column NULL nahi ho sakta (required field)
    @Column(nullable = false)
    
    // adminName - Admin ka naam
    // Database mein "admin_name" column hoga (by default variable name se column name banta hai)
    private String adminName;

    // ========== ADMIN EMAIL ==========
    // @Column with two constraints:
    // nullable = false - Email required hai (NULL nahi ho sakta)
    // unique = true - Email unique hona chahiye (duplicate emails allowed nahi)
    @Column(nullable = false, unique = true)
    
    // adminEmail - Admin ka email address
    // Login ke liye use hoga
    private String adminEmail;

    // ========== ADMIN PASSWORD ==========
    // @Column with nullable = false - Password required hai
    @Column(nullable = false)
    
    // adminPassword - Admin ka password
    // Login authentication ke liye use hoga
    private String adminPassword;

    // ========== ADMIN PHONE NUMBER ==========
    // adminNumber - Admin ka phone number
    // Optional field hai isliye koi constraint nahi diya
    private String adminNumber;

    // ========== GETTERS & SETTERS ==========
    // Getter methods - fields ki values read karne ke liye
    // Setter methods - fields ki values set/modify karne ke liye
    
    // adminId ka getter - adminId read karne ke liye
    public Integer getAdminId() {
        return adminId;
    }

    // adminId ka setter - adminId set/modify karne ke liye
    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    // adminName ka getter - adminName read karne ke liye
    public String getAdminName() {
        return adminName;
    }

    // adminName ka setter - adminName set/modify karne ke liye
    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    // adminEmail ka getter - adminEmail read karne ke liye
    public String getAdminEmail() {
        return adminEmail;
    }

    // adminEmail ka setter - adminEmail set/modify karne ke liye
    public void setAdminEmail(String adminEmail) {
        this.adminEmail = adminEmail;
    }

    // adminPassword ka getter - adminPassword read karne ke liye
    public String getAdminPassword() {
        return adminPassword;
    }

    // adminPassword ka setter - adminPassword set/modify karne ke liye
    public void setAdminPassword(String adminPassword) {
        this.adminPassword = adminPassword;
    }

    // adminNumber ka getter - adminNumber read karne ke liye
    public String getAdminNumber() {
        return adminNumber;
    }

    // adminNumber ka setter - adminNumber set/modify karne ke liye
    public void setAdminNumber(String adminNumber) {
        this.adminNumber = adminNumber;
    }
}