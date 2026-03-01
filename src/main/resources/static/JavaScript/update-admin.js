/**
 * Pavan Tea - Update Admin JavaScript
 * Handles auto-redirect, form validation, and password toggle
 * 
 * Yeh file admin update page ke saare interactive features handle karti hai:
 * - Auto redirect after successful update
 * - Form validation (name, email, phone)
 * - Password visibility toggle
 * - Unsaved changes warning
 */

// DOMContentLoaded - jab poora page load ho jaye tab yeh code chale
document.addEventListener('DOMContentLoaded', function() {
    
    'use strict';  // Strict mode - better error handling
    
    // ===== AUTO REDIRECT AFTER SUCCESSFUL UPDATE =====
    // Jab update successful hota hai to success alert dikhta hai aur auto redirect hota hai
    const successAlert = document.getElementById('successAlert');
    if (successAlert) {
        console.log('✅ Update successful! Redirecting to admin dashboard...');
        
        let seconds = 2;  // 2 seconds countdown
        const countdownEl = document.getElementById('countdown');
        
        // Start countdown timer - har second update hota hai
        const timer = setInterval(function() {
            seconds--;
            if (countdownEl) {
                countdownEl.textContent = seconds;  // Update countdown display
            }
            
            if (seconds <= 0) {
                clearInterval(timer);  // Stop timer
                window.location.href = '/admin/services';  // Redirect to admin dashboard
            }
        }, 1000);  // 1000ms = 1 second
    }
    
    // ===== FORM SUBMISSION LOADING STATE =====
    // Jab form submit hota hai to button disabled ho jata hai aur loading spinner dikhta hai
    const updateForm = document.getElementById('updateForm');
    const submitBtn = document.getElementById('submitBtn');
    
    if (updateForm) {
        updateForm.addEventListener('submit', function(e) {
            // Validate form before submission
            if (!validateForm()) {
                e.preventDefault();  // Form submit mat karo agar validation fail ho
                return;
            }
            
            // Show loading state
            submitBtn.disabled = true;  // Button disable karo (double submission rokne ke liye)
            submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i><span>Updating...</span><i class="fas fa-arrow-right"></i>';
        });
    }
    
    // ===== FORM VALIDATION =====
    // Saare fields ko validate karta hai before submission
    function validateForm() {
        const nameInput = document.getElementById('adminName');
        const emailInput = document.getElementById('adminEmail');
        const phoneInput = document.getElementById('adminNumber');
        
        let isValid = true;
        
        // Validate Name (minimum 3 characters)
        if (nameInput && nameInput.value.length < 3) {
            showFieldError(nameInput, 'Name must be at least 3 characters');
            isValid = false;
        }
        
        // Validate Email - standard email format check
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;  // Simple but effective email regex
        if (emailInput && !emailRegex.test(emailInput.value)) {
            showFieldError(emailInput, 'Please enter a valid email address');
            isValid = false;
        }
        
        // Validate Phone (10 digits)
        const phoneRegex = /^[0-9]{10}$/;  // Exactly 10 digits
        if (phoneInput && !phoneRegex.test(phoneInput.value)) {
            showFieldError(phoneInput, 'Phone number must be 10 digits');
            isValid = false;
        }
        
        return isValid;
    }
    
    // ===== SHOW FIELD ERROR =====
    // Jab field invalid ho to error message show karta hai
    function showFieldError(input, message) {
        input.style.borderColor = '#dc3545';  // Red border
        
        // Remove existing error message agar already ho to
        const existingError = input.parentNode.querySelector('.field-error');
        if (existingError) {
            existingError.remove();
        }
        
        // Add error message
        const errorDiv = document.createElement('div');
        errorDiv.className = 'field-error';
        errorDiv.style.cssText = `
            color: #dc3545;  /* Red text */
            font-size: 12px;
            margin-top: 5px;
            margin-left: 5px;
        `;
        errorDiv.innerHTML = `<i class="fas fa-exclamation-circle"></i> ${message}`;
        
        input.parentNode.appendChild(errorDiv);  // Input ke parent mein append karo
        
        // Remove error on input - jab user dubara type kare to error hat jaye
        input.addEventListener('input', function() {
            this.style.borderColor = '';  // Default border color
            const error = this.parentNode.querySelector('.field-error');
            if (error) error.remove();
        }, { once: true });  // Sirf ek baar chalega
    }
    
    // ===== PHONE NUMBER VALIDATION & FORMATTING =====
    const phoneInput = document.getElementById('adminNumber');
    if (phoneInput) {
        phoneInput.addEventListener('input', function(e) {
            // Allow only numbers - replace non-digits with empty string
            this.value = this.value.replace(/[^0-9]/g, '').slice(0, 10);  // Max 10 digits
            
            // Remove error if valid (10 digits)
            if (this.value.length === 10) {
                this.style.borderColor = '#28a745';  // Green border
                const error = this.parentNode.querySelector('.field-error');
                if (error) error.remove();
            }
        });
    }
    
    // ===== EMAIL VALIDATION =====
    const emailInput = document.getElementById('adminEmail');
    if (emailInput) {
        emailInput.addEventListener('input', function() {
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (emailRegex.test(this.value)) {
                this.style.borderColor = '#28a745';  // Green for valid
            } else {
                this.style.borderColor = this.value.length > 0 ? '#dc3545' : '';  // Red for invalid
            }
        });
    }
    
    // ===== NAME VALIDATION =====
    const nameInput = document.getElementById('adminName');
    if (nameInput) {
        nameInput.addEventListener('input', function() {
            if (this.value.length >= 3) {
                this.style.borderColor = '#28a745';  // Green for valid
            } else {
                this.style.borderColor = this.value.length > 0 ? '#dc3545' : '';  // Red for invalid
            }
        });
    }
});

// ===== TOGGLE PASSWORD VISIBILITY =====
// Password field mein eye icon click karne par password show/hide karta hai
function togglePassword() {
    const passwordInput = document.getElementById('adminPassword');
    const toggleIcon = document.querySelector('.toggle-password');
    
    if (passwordInput) {
        if (passwordInput.type === 'password') {
            passwordInput.type = 'text';  // Show password
            toggleIcon.classList.remove('fa-eye');
            toggleIcon.classList.add('fa-eye-slash');  // Eye with slash icon
        } else {
            passwordInput.type = 'password';  // Hide password
            toggleIcon.classList.remove('fa-eye-slash');
            toggleIcon.classList.add('fa-eye');  // Normal eye icon
        }
    }
}

// ===== CONFIRM BEFORE LEAVING UNSAVED CHANGES =====
// Agar user ne form mein changes kiye hain aur page leave kar raha hai to warning dikhao
window.addEventListener('beforeunload', function(e) {
    const form = document.getElementById('updateForm');
    const submitBtn = document.getElementById('submitBtn');
    
    // Sirf check karo agar form exist karta hai aur submit button disabled nahi hai (form already submitted nahi hua)
    if (form && !submitBtn.disabled) {
        // Check if any fields are modified
        const nameInput = document.getElementById('adminName');
        const emailInput = document.getElementById('adminEmail');
        const phoneInput = document.getElementById('phoneNumber');
        
        // Default values (original values from database)
        const originalName = nameInput ? nameInput.defaultValue : '';
        const originalEmail = emailInput ? emailInput.defaultValue : '';
        const originalPhone = phoneInput ? phoneInput.defaultValue : '';
        
        // Compare current values with original
        if (nameInput.value !== originalName ||
            emailInput.value !== originalEmail ||
            phoneInput.value !== originalPhone) {
            
            // Browser ka default confirmation dialog show karo
            e.preventDefault();
            e.returnValue = 'You have unsaved changes. Are you sure you want to leave?';
            return e.returnValue;
        }
    }
});