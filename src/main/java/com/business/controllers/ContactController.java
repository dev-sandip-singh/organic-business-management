package com.business.controllers;

import com.business.services.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ContactController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/contact/send-message")
    @ResponseBody
    public String sendMessage(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String subject,
            @RequestParam String message) {
        
        try {
            // Admin/Founder ko email bhejo
            String toEmail = "hellosandip404@gmail.com";  // Founder ka email
            String emailSubject = "📬 New Contact Form Message: " + subject;
            
            String emailBody = String.join("\n",
                "You have received a new message from the website contact form.",
                "",
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━",
                "📋 SENDER DETAILS",
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━",
                "Name: " + name,
                "Email: " + email,
                "Subject: " + subject,
                "",
                "📝 MESSAGE",
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━",
                message,
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━",
                "",
                "This message was sent from the Shree Ram Tea website contact form.",
                "Please reply directly to: " + email
            );
            
            // Email send karo
            emailService.sendEmail(toEmail, emailSubject, emailBody);
            
            // Confirmation email user ko bhejo
            String userSubject = "🙏 Thank you for contacting Shree Ram Tea";
            String userBody = String.join("\n",
                "Dear " + name + ",",
                "",
                "Thank you for reaching out to us!",
                "",
                "We have received your message and will get back to you within 24 hours.",
                "",
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━",
                "📋 YOUR MESSAGE DETAILS",
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━",
                "Subject: " + subject,
                "Message: " + message,
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━",
                "",
                "Best regards,",
                "Shree Ram Tea Team 🍃",
                "",
                "📞 Call us: +91 63720 44266",
                "📧 Email: shreeram488@gmail.com"
            );
            
            emailService.sendEmail(email, userSubject, userBody);
            
            return "✅ Message sent successfully! We'll get back to you soon.";
            
        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Failed to send message: " + e.getMessage();
        }
    }
}