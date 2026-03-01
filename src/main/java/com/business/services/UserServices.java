package com.business.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.business.entities.User;
import com.business.repositories.UserRepository;

// @Service annotation batata hai ki yeh class Spring Service hai
// User-related saari business logic yahan handle hoti hai
@Service
public class UserServices {

    // @Autowired se Spring automatically UserRepository inject karega
    // Repository database operations ke liye use hota hai
    @Autowired
    private UserRepository userRepository;

    // ========== GET ALL USERS ==========
    // Yeh method saare users ki list return karta hai
    public List<User> getAllUser() {
        // userRepository.findAll() - database se saare user records fetch karta hai
        return userRepository.findAll();
    }

    // ========== GET USER BY ID ==========
    // Yeh method ID ke basis par user fetch karta hai
    public User getUser(Long id) {
        // findById() optional return karta hai, agar nahi mila to null return karo
        return userRepository.findById(id).orElse(null);
    }

    // ========== GET USER BY EMAIL ==========
    // Yeh method email ke basis par user fetch karta hai
    // Login ke time use hota hai
    public User getUserByEmail(String email) {
        // Custom repository method use kar rahe hain
        return userRepository.findByUemail(email);
    }

    // ========== ADD NEW USER ==========
    // Yeh method naya user add karta hai
    public User addUser(User user) {
        // userRepository.save() - user object ko database mein save karta hai
        // Returns the saved user with generated ID
        return userRepository.save(user);
    }

    // ===== 🔥 FIXED: Update user WITHOUT touching orders collection =====
    // Yeh method existing user ko update karta hai
    // IMPORTANT: Orders collection ko touch nahi karta - circular reference se bachata hai
    public User updateUser(User updatedUser, Long id) {
        // Pehle check karo user exist karta hai ya nahi
        Optional<User> optional = userRepository.findById(id);
        
        if (optional.isPresent()) {
            // Agar user mil gaya to existingUser variable mein store karo
            User existingUser = optional.get();
            
            // ✅ Only update basic fields - DO NOT TOUCH orders collection
            // Sirf basic fields update karo - orders list ko mat chhedo
            existingUser.setUname(updatedUser.getUname());      // Name update
            existingUser.setUemail(updatedUser.getUemail());    // Email update
            existingUser.setUnumber(updatedUser.getUnumber());  // Phone number update
            
            // ✅ Password update only if provided
            // Agar password field null ya empty hai to password update mat karo
            // Isse accidental password change se bachav hota hai
            if (updatedUser.getUpassword() != null && !updatedUser.getUpassword().isEmpty()) {
                existingUser.setUpassword(updatedUser.getUpassword()); // Password update
            }
            
            // ✅ Save existing user with untouched orders collection
            // Orders collection automatically handle ho jayegi kyunki humne use set nahi kiya
            return userRepository.save(existingUser);
        } else {
            // Agar user nahi mila to exception throw karo
            throw new RuntimeException("User not found with ID: " + id);
        }
    }

    // ========== DELETE USER ==========
    // Yeh method user ko delete karta hai
    public void deleteUser(Long id) {
        // CascadeType.ALL ke wajah se user delete hote hi uske saare orders bhi delete honge
        userRepository.deleteById(id);
    }

    // ========== VALIDATE LOGIN CREDENTIALS ==========
    // Yeh method login credentials validate karta hai
    public boolean validateLoginCredentials(String email, String password) {
        // Email se user fetch karo
        User user = userRepository.findByUemail(email);
        
        // Agar user mila aur password match karta hai to true return karo
        // Agar user nahi mila to false return hoga (null check)
        return user != null && user.getUpassword().equals(password);
    }
}