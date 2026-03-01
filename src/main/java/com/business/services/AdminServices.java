package com.business.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.business.entities.Admin;
import com.business.repositories.AdminRepository;

// @Service annotation batata hai ki yeh class Spring Service hai
// Service layer mein business logic hoti hai
@Service
public class AdminServices {

    // @Autowired se Spring automatically AdminRepository inject karega
    // Repository database operations ke liye use hota hai
    @Autowired
    private AdminRepository adminRepository;

    // ========== GET ALL ADMINS ==========
    // Yeh method saare admins ki list return karta hai
    public List<Admin> getAll() {
        // adminRepository.findAll() - database se saare admin records fetch karta hai
        return adminRepository.findAll();
    }

    // ========== GET ADMIN BY ID ==========
    // Yeh method ID ke basis par admin fetch karta hai
    public Admin getAdmin(Integer id) {
        // findById() optional return karta hai, agar nahi mila to null return karo
        return adminRepository.findById(id).orElse(null);
    }

    // ========== ADD ADMIN ==========
    // Yeh method naya admin add karta hai
    public void addAdmin(Admin admin) {
        // adminRepository.save() - admin object ko database mein save karta hai
        adminRepository.save(admin);
    }

    // ========== 🔥 FIXED: UPDATE ADMIN (Method name: updateAdmin) ==========
    // Yeh method existing admin ko update karta hai
    // 🔥 Method name changed from update → updateAdmin (more descriptive)
    public void updateAdmin(Admin admin, int id) {  
        try {
            // Pehle check karo ki admin exist karta hai ya nahi
            Optional<Admin> optional = this.adminRepository.findById(id);
            
            if (optional.isPresent()) {
                // Agar admin mil gaya to existingAdmin variable mein store karo
                Admin existingAdmin = optional.get();
                
                // ===== UPDATE FIELDS =====
                // Existing admin ke fields ko update karo with new values
                existingAdmin.setAdminName(admin.getAdminName());      // Name update
                existingAdmin.setAdminEmail(admin.getAdminEmail());    // Email update
                existingAdmin.setAdminNumber(admin.getAdminNumber());  // Phone number update
                
                // 🔥 IMPORTANT: Don't update password if not provided
                // Agar password field null ya empty hai to password update mat karo
                // Isse accidental password change se bachav hota hai
                if (admin.getAdminPassword() != null && !admin.getAdminPassword().isEmpty()) {
                    existingAdmin.setAdminPassword(admin.getAdminPassword()); // Password update
                }
                
                // Update kiye hue admin ko database mein save karo
                this.adminRepository.save(existingAdmin);
            } else {
                // Agar admin nahi mila to exception throw karo
                throw new RuntimeException("Admin not found with ID: " + id);
            }
        } catch (Exception e) {
            // Koi bhi error aaye to runtime exception throw karo
            throw new RuntimeException("Error updating admin: " + e.getMessage());
        }
    }

    // ========== 🔥 FIXED: DELETE ADMIN (Method name: deleteAdmin) ==========
    // Yeh method admin ko delete karta hai
    // 🔥 Method name changed from delete → deleteAdmin (more descriptive)
    public void deleteAdmin(Integer id) {  
        try {
            // Check karo ki admin exist karta hai ya nahi
            if (adminRepository.existsById(id)) {
                // Agar exist karta hai to delete kar do
                adminRepository.deleteById(id);
            } else {
                // Agar nahi mila to exception throw karo
                throw new RuntimeException("Admin not found with ID: " + id);
            }
        } catch (Exception e) {
            // Error aaye to runtime exception throw karo
            throw new RuntimeException("Error deleting admin: " + e.getMessage());
        }
    }

    // ========== 🔥 BACKWARD COMPATIBILITY: Old method names ==========
    // Purane code mein jo methods use hue hain unke liye compatibility methods
    // Yeh methods new methods ko call karte hain
    
    public void update(Admin admin, int id) {
        updateAdmin(admin, id);  // Calls the new method
    }

    public void delete(Integer id) {
        deleteAdmin(id);  // Calls the new method
    }

    // ========== VALIDATE ADMIN CREDENTIALS ==========
    // Yeh method admin login credentials validate karta hai
    public boolean validateAdminCredentials(String email, String password) {
        // Email se admin fetch karo
        Admin admin = adminRepository.findByAdminEmail(email);
        
        // Agar admin nahi mila to false return karo
        if (admin == null) {
            return false;
        }
        
        // Password match karo aur result return karo
        return admin.getAdminPassword().equals(password);
    }
    
    // ========== GET ADMIN BY EMAIL ==========
    // Yeh method email ke basis par admin fetch karta hai
    public Admin getAdminByEmail(String email) {
        return adminRepository.findByAdminEmail(email);
    }
    
    // ========== COUNT ADMINS ==========
    // Yeh method total admins ki count return karta hai
    public long countAdmins() {
        return adminRepository.count(); // Database se count fetch karo
    }
}