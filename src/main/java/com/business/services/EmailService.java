package com.business.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.List;  // 🔥 YEH IMPORT ADD KARO - List use karne ke liye

// @Service annotation batata hai ki yeh class Spring Service hai
// Email-related saari functionality yahan handle hoti hai
@Service
public class EmailService {

    // @Autowired se Spring automatically JavaMailSender inject karega
    // JavaMailSender email bhejne ke liye Spring ka built-in interface hai
    @Autowired
    private JavaMailSender mailSender;

    // ========== 1️⃣ BASIC SEND EMAIL ==========
    // Yeh sabse basic email sending method hai
    // Saare dusre methods isi method ko call karte hain
    public void sendEmail(String to, String subject, String body) {
        try {
            // SimpleMailMessage object create karo - basic email ke liye
            SimpleMailMessage message = new SimpleMailMessage();
            
            // Email ke fields set karo
            message.setTo(to);                          // Receiver ka email
            message.setSubject(subject);                 // Email subject
            message.setText(body);                       // Email body/content
            message.setFrom("hellosandip404@gmail.com"); // Sender ka email (fixed)
            
            // MailSender ka send method call karo
            mailSender.send(message);
            
            // Success log console mein print karo
            System.out.println("✅ Email sent successfully to: " + to);
            
        } catch (Exception e) {
            // Agar koi error aaye to log karo
            System.out.println("❌ Email sending failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== 2️⃣ ORDER CONFIRMATION EMAIL ==========
    // Jab user order place karta hai to confirmation email bhejta hai
    public void sendOrderConfirmation(String to, String userName, 
                                     String productName, int quantity, 
                                     double totalAmount, String orderId) {
        // Email subject set karo
        String subject = "🎉 Order Confirmed - Pavan Tea";
        
        // Email body format karo with order details
        String body = "Dear " + userName + ",\n\n"
                + "Thank you for shopping with Pavan Tea!\n\n"
                + "✅ Your order has been successfully placed.\n\n"
                + "📋 ORDER DETAILS:\n"
                + "------------------------\n"
                + "Order ID: " + orderId + "\n"
                + "Product: " + productName + "\n"
                + "Quantity: " + quantity + "\n"
                + "Total Amount: ₹" + totalAmount + "\n"
                + "Date: " + new java.util.Date() + "\n"
                + "------------------------\n\n"
                + "🚚 Your order will be delivered within 3-5 business days.\n\n"
                + "Track your order: http://localhost:2330/user/orders\n\n"
                + "For any queries, contact us at support@pavantea.com\n\n"
                + "Best regards,\n"
                + "Pavan Tea Team 🍃";
        
        // Basic sendEmail method call karo
        sendEmail(to, subject, body);
    }

    // ========== 3️⃣ ORDER STATUS UPDATE EMAIL ==========
    // Jab order ki status change hoti hai (Pending → Processing → Shipped → Delivered)
    public void sendOrderStatusUpdate(String to, String userName, 
                                     String orderId, String status) {
        String subject = "📦 Order Status Update - Pavan Tea";
        
        String body = "Dear " + userName + ",\n\n"
                + "Your order status has been updated.\n\n"
                + "Order ID: " + orderId + "\n"
                + "New Status: " + status + "\n\n"
                + "Track your order: http://localhost:2330/user/orders\n\n"
                + "Thank you for choosing Pavan Tea!\n\n"
                + "Regards,\n"
                + "Pavan Tea Team 🍃";
        
        sendEmail(to, subject, body);
    }

    // ========== 4️⃣ WELCOME EMAIL FOR NEW USERS ==========
    // Jab naya user register karta hai to welcome email bhejta hai
    public void sendWelcomeEmail(String to, String userName) {
        String subject = "🙏 Welcome to Pavan Tea Family!";
        
        String body = "Dear " + userName + ",\n\n"
                + "Welcome to Pavan Tea! We're thrilled to have you on board.\n\n"
                + "🍃 Explore our finest collection of organic teas:\n"
                + "   • Green Tea - Fresh & Detoxifying\n"
                + "   • Masala Chai - Spicy & Aromatic\n"
                + "   • Herbal Tea - Natural & Calming\n"
                + "   • Black Tea - Bold & Strong\n\n"
                + "🛒 Start shopping: http://localhost:2330/user/products\n\n"
                + "🎁 Use code WELCOME10 for 10% off on your first order!\n\n"
                + "Happy sipping! ☕\n\n"
                + "Warm regards,\n"
                + "Pavan Tea Team 🍃";
        
        sendEmail(to, subject, body);
    }

    // ========== 5️⃣ PAYMENT SUCCESS EMAIL ==========
    // Jab payment successful ho jata hai to email bhejta hai
    public void sendPaymentSuccessEmail(String to, String userName, 
                                       String orderId, double amount, 
                                       String transactionId) {
        String subject = "💳 Payment Successful - Pavan Tea";
        
        String body = "Dear " + userName + ",\n\n"
                + "Your payment has been successfully processed.\n\n"
                + "💰 PAYMENT DETAILS:\n"
                + "------------------------\n"
                + "Order ID: " + orderId + "\n"
                + "Transaction ID: " + transactionId + "\n"
                + "Amount Paid: ₹" + amount + "\n"
                + "Date: " + new java.util.Date() + "\n"
                + "------------------------\n\n"
                + "📦 Your order is now being processed.\n\n"
                + "Track your order: http://localhost:2330/user/orders\n\n"
                + "Thank you for shopping with us!\n\n"
                + "Regards,\n"
                + "Pavan Tea Team 🍃";
        
        sendEmail(to, subject, body);
    }

    // ========== 6️⃣ CUSTOM EMAIL WITH HTML ==========
    // Custom email bhejne ke liye (kisi bhi subject/body ke saath)
    public void sendCustomEmail(String to, String subject, String body) {
        sendEmail(to, subject, body);
    }

    // ========== 7️⃣ BULK EMAIL (for admin use) ==========
    // Ek saath multiple recipients ko email bhejne ke liye
    public void sendBulkEmail(List<String> recipients, String subject, String body) {
        for (String to : recipients) {
            sendEmail(to, subject, body);  // Har recipient ko alag email bhejo
            
            try {
                Thread.sleep(1000); // Wait 1 second between emails (rate limiting)
                // Isse email server par load nahi padega
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // Interrupt flag set karo
            }
        }
    }

    // ========== 8️⃣ FORGOT PASSWORD EMAIL ==========
    // Jab user password bhool jata hai to reset link bhejta hai
    public void sendPasswordResetEmail(String to, String userName, String resetLink) {
        String subject = "🔐 Password Reset Request - Pavan Tea";
        
        String body = "Dear " + userName + ",\n\n"
                + "We received a request to reset your password.\n\n"
                + "Click the link below to reset your password:\n"
                + resetLink + "\n\n"
                + "This link will expire in 24 hours.\n\n"
                + "If you didn't request this, please ignore this email.\n\n"
                + "Regards,\n"
                + "Pavan Tea Team 🍃";
        
        sendEmail(to, subject, body);
    }

    // ========== 9️⃣ ORDER SHIPPED EMAIL ==========
    // Jab order ship ho jata hai to tracking number ke saath email
    public void sendOrderShippedEmail(String to, String userName, 
                                     String orderId, String trackingNumber) {
        String subject = "🚚 Your Order Has Been Shipped - Pavan Tea";
        
        String body = "Dear " + userName + ",\n\n"
                + "Great news! Your order has been shipped.\n\n"
                + "📋 SHIPPING DETAILS:\n"
                + "------------------------\n"
                + "Order ID: " + orderId + "\n"
                + "Tracking Number: " + trackingNumber + "\n"
                + "Estimated Delivery: 3-5 business days\n"
                + "------------------------\n\n"
                + "Track your package: http://localhost:2330/user/order/track/" + orderId + "\n\n"
                + "Thank you for choosing Pavan Tea!\n\n"
                + "Regards,\n"
                + "Pavan Tea Team 🍃";
        
        sendEmail(to, subject, body);
    }

    // ========== 🔟 ORDER DELIVERED EMAIL ==========
    // Jab order deliver ho jata hai to confirmation email
    public void sendOrderDeliveredEmail(String to, String userName, String orderId) {
        String subject = "✅ Order Delivered - Pavan Tea";
        
        String body = "Dear " + userName + ",\n\n"
                + "Your order has been delivered!\n\n"
                + "We hope you enjoy your tea. Please take a moment to rate your purchase.\n\n"
                + "📦 Order ID: " + orderId + "\n\n"
                + "Leave a review: http://localhost:2330/user/order/" + orderId + "/review\n\n"
                + "Thank you for shopping with Pavan Tea!\n\n"
                + "Regards,\n"
                + "Pavan Tea Team 🍃";
        
        sendEmail(to, subject, body);
    }

    // ========== 1️⃣1️⃣ BIRTHDAY/WISH EMAIL ==========
    // User ke birthday par special discount offer email
    public void sendBirthdayWishEmail(String to, String userName) {
        String subject = "🎂 Happy Birthday - Pavan Tea";
        
        String body = "Dear " + userName + ",\n\n"
                + "Happy Birthday! 🎉\n\n"
                + "As a special gift, enjoy 20% off on your next purchase!\n\n"
                + "Use code: BDAY20 at checkout.\n\n"
                + "Shop now: http://localhost:2330/user/products\n\n"
                + "Best wishes,\n"
                + "Pavan Tea Team 🍃";
        
        sendEmail(to, subject, body);
    }

    // ========== 1️⃣2️⃣ FEEDBACK REQUEST EMAIL ==========
    // Order deliver hone ke baad feedback maangne ke liye email
    public void sendFeedbackRequestEmail(String to, String userName, String orderId) {
        String subject = "📝 Share Your Feedback - Pavan Tea";
        
        String body = "Dear " + userName + ",\n\n"
                + "We hope you're enjoying your Pavan Tea purchase!\n\n"
                + "We'd love to hear your feedback. It helps us serve you better.\n\n"
                + "Share your thoughts: http://localhost:2330/user/feedback?order=" + orderId + "\n\n"
                + "As a thank you, get 15% off your next order!\n\n"
                + "Regards,\n"
                + "Pavan Tea Team 🍃";
        
        sendEmail(to, subject, body);
    }
}