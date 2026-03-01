package com.business.controllers;

import com.business.entities.PaymentTransaction;
import com.business.entities.Orders;
import com.business.entities.User;
import com.business.entities.Product;
import com.business.repositories.PaymentTransactionRepository;
import com.business.repositories.OrderRepository;
import com.business.repositories.UserRepository;
import com.business.repositories.ProductRepository;
import com.business.services.EmailService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;  // 🔥 IMPORT THIS

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaymentTransactionRepository paymentRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private EmailService emailService;

    // ========== INITIATE PAYMENT (GET REQUEST) ==========
    @GetMapping("/initiate")
    public String initiatePaymentGet(@RequestParam(required = false) Long productId,
                                     @RequestParam(required = false) String productName,
                                     @RequestParam(required = false) Double amount,
                                     @RequestParam(required = false) Integer quantity,
                                     @RequestParam(required = false) Long userId,
                                     HttpSession session,
                                     Model model) {
        try {
            logger.info("=== INITIATE PAYMENT GET CALLED ===");
            logger.info("ProductId: {}, ProductName: {}, Amount: {}, Quantity: {}", 
                       productId, productName, amount, quantity);
            
            if (productId == null || productName == null || amount == null || quantity == null) {
                logger.error("Missing parameters!");
                model.addAttribute("error", "Missing payment parameters");
                return "error-page";
            }
            
            Long finalUserId = userId;
            if (finalUserId == null) {
                User loggedInUser = (User) session.getAttribute("loggedInUser");
                if (loggedInUser != null) {
                    finalUserId = loggedInUser.getUId().longValue();
                    logger.info("✅ Got userId from session: {}", finalUserId);
                } else {
                    logger.warn("⚠️ No user logged in!");
                }
            }
            
            String orderId = "ORD" + System.currentTimeMillis() + 
                           UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            
            PaymentTransaction transaction = new PaymentTransaction();
            transaction.setOrderId(orderId);
            transaction.setProductId(productId);
            transaction.setProductName(productName);
            transaction.setAmount(amount * quantity);
            transaction.setQuantity(quantity);
            transaction.setUserId(finalUserId);
            transaction.setStatus("PENDING");
            transaction.setPaymentMethod("DUMMY_CARD");
            transaction.setCreatedAt(new java.util.Date());
            
            logger.info("Saving transaction with userId: {}", finalUserId);
            paymentRepository.save(transaction);
            logger.info("✅ Transaction saved successfully!");
            
            model.addAttribute("orderId", orderId);
            model.addAttribute("productName", productName);
            model.addAttribute("amount", amount * quantity);
            model.addAttribute("quantity", quantity);
            
            return "payment-gateway";
            
        } catch (Exception e) {
            logger.error("❌ Error in initiatePayment: ", e);
            model.addAttribute("error", e.getMessage());
            return "error-page";
        }
    }

    // ========== INITIATE PAYMENT (POST REQUEST) ==========
    @PostMapping("/initiate")
    public String initiatePaymentPost(@RequestParam Long productId,
                                      @RequestParam String productName,
                                      @RequestParam Double amount,
                                      @RequestParam Integer quantity,
                                      @RequestParam(required = false) Long userId,
                                      HttpSession session,
                                      Model model) {
        return initiatePaymentGet(productId, productName, amount, quantity, userId, session, model);
    }

    // ========== PROCESS PAYMENT - WITH ORDER CREATION ==========
    @PostMapping("/process")
    @ResponseBody
    public Map<String, Object> processPayment(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            logger.info("=== PROCESS PAYMENT CALLED ===");
            logger.info("Payload: {}", payload);
            
            String orderId = (String) payload.get("orderId");
            String cardNumber = (String) payload.get("cardNumber");
            
            if (orderId == null || cardNumber == null) {
                response.put("success", false);
                response.put("message", "Missing required fields");
                return response;
            }
            
            PaymentTransaction transaction = paymentRepository.findByOrderId(orderId);
            logger.info("Transaction found: {}", transaction != null ? "YES" : "NO");
            
            if (transaction != null) {
                logger.info("Transaction details - ID: {}, ProductId: {}, UserId: {}", 
                           transaction.getOrderId(), transaction.getProductId(), transaction.getUserId());
                
                String transactionId = "TXN" + System.currentTimeMillis() + 
                                     UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                
                transaction.setStatus("SUCCESS");
                transaction.setTransactionId(transactionId);
                transaction.setCardLastFour(cardNumber.substring(cardNumber.length() - 4));
                transaction.setPaymentMethod("CREDIT_CARD");
                transaction.setUpdatedAt(new java.util.Date());
                
                paymentRepository.save(transaction);
                logger.info("Transaction updated to SUCCESS");
                
                // ===== ORDER CREATION =====
                boolean orderCreated = false;
                
                try {
                    User user = null;
                    if (transaction.getUserId() != null) {
                        user = userRepository.findById(transaction.getUserId()).orElse(null);
                        logger.info("User found: {}", user != null ? user.getUname() : "NO");
                    } else {
                        logger.error("❌ UserId is NULL in transaction!");
                    }
                    
                    Product product = null;
                    if (transaction.getProductId() != null) {
                        Long productIdLong = transaction.getProductId();
                        Integer productIdInt = productIdLong.intValue();
                        product = productRepository.findById(productIdInt).orElse(null);
                        logger.info("Product found: {} (ID: {})", 
                                   product != null ? product.getPname() : "NO", productIdInt);
                    } else {
                        logger.error("❌ ProductId is NULL in transaction!");
                    }
                    
                    if (user != null && product != null) {
                        List<Orders> existingOrders = orderRepository.findByUserAndProduct(user, product);
                        
                        if (existingOrders.isEmpty()) {
                            Orders order = new Orders();
                            order.setUser(user);
                            order.setProduct(product);
                            order.setoName(transaction.getProductName());
                            order.setoPrice(transaction.getAmount() / transaction.getQuantity());
                            order.setoQuantity(transaction.getQuantity());
                            order.setTotalAmmout(transaction.getAmount());
                            order.setOrderDate(transaction.getUpdatedAt() != null ? 
                                              transaction.getUpdatedAt() : new java.util.Date());
                            order.setStatus("Pending");
                            
                            Orders savedOrder = orderRepository.save(order);
                            logger.info("✅✅✅ ORDER CREATED - ID: {}", savedOrder.getoId());
                            orderCreated = true;
                            
                            try {
                                emailService.sendOrderConfirmation(
                                    user.getUemail(),
                                    user.getUname(),
                                    product.getPname(),
                                    transaction.getQuantity(),
                                    transaction.getAmount(),
                                    String.valueOf(savedOrder.getoId())
                                );
                                logger.info("✅ Email sent to: {}", user.getUemail());
                            } catch (Exception e) {
                                logger.error("❌ Email failed: {}", e.getMessage());
                            }
                        } else {
                            logger.info("Order already exists for this transaction");
                            orderCreated = true;
                        }
                    } else {
                        logger.error("❌ Cannot create order - User or Product is NULL");
                    }
                } catch (Exception e) {
                    logger.error("❌ Order creation exception: {}", e.getMessage());
                    e.printStackTrace();
                }
                
                response.put("success", true);
                response.put("message", "Payment processed successfully!" + (orderCreated ? " Order created." : " But order not created."));
                response.put("transactionId", transactionId);
                response.put("orderId", orderId);
                response.put("amount", transaction.getAmount());
                response.put("orderCreated", orderCreated);
                
            } else {
                logger.warn("Transaction not found for orderId: {}", orderId);
                response.put("success", false);
                response.put("message", "Invalid order session!");
            }
            
        } catch (Exception e) {
            logger.error("Error processing payment: ", e);
            response.put("success", false);
            response.put("message", "Payment failed: " + e.getMessage());
        }
        
        return response;
    }

    // ========== 🔥 FIXED PAYMENT HISTORY - ONLY LOGGED IN USER + ADMIN VIEW ==========
    @GetMapping("/history")
    public String paymentHistory(HttpSession session, 
                                @RequestParam(required = false) Boolean admin,
                                Model model, 
                                RedirectAttributes redirectAttributes) {  // 🔥 Now works with import
        try {
            // Check if user is logged in
            User loggedInUser = (User) session.getAttribute("loggedInUser");
            
            if (loggedInUser == null) {
                redirectAttributes.addFlashAttribute("error", "❌ Please login first");
                return "redirect:/login";
            }
            
            logger.info("Fetching payment history for user ID: {}", loggedInUser.getUId());
            logger.info("Admin view requested: {}", admin != null && admin);
            
            if (admin != null && admin) {
                List<PaymentTransaction> allTransactions = 
                    paymentRepository.findAllByOrderByCreatedAtDesc();
                model.addAttribute("transactions", allTransactions);
                model.addAttribute("adminView", true);
                model.addAttribute("pageTitle", "All Payment Transactions (Admin View)");
                
                logger.info("Admin view - found {} transactions", allTransactions.size());
            } else {
                List<PaymentTransaction> userTransactions = 
                    paymentRepository.findByUserIdOrderByCreatedAtDesc(loggedInUser.getUId());
                model.addAttribute("transactions", userTransactions);
                model.addAttribute("adminView", false);
                model.addAttribute("pageTitle", "My Payment History");
                
                logger.info("User view - found {} transactions", userTransactions.size());
            }
            
            model.addAttribute("user", loggedInUser);
            return "payment-history";
            
        } catch (Exception e) {
            logger.error("Error in paymentHistory: ", e);
            model.addAttribute("error", "❌ Error loading payment history: " + e.getMessage());
            return "error-page";
        }
    }

    // ========== PAYMENT SUCCESS PAGE ==========
    @GetMapping("/success/{orderId}")
    public String paymentSuccess(@PathVariable String orderId, Model model) {
        try {
            PaymentTransaction transaction = paymentRepository.findByOrderId(orderId);
            if (transaction != null) {
                model.addAttribute("orderId", transaction.getOrderId());
                model.addAttribute("transactionId", transaction.getTransactionId());
                model.addAttribute("amount", transaction.getAmount());
                model.addAttribute("productName", transaction.getProductName());
                model.addAttribute("cardLastFour", transaction.getCardLastFour());
                model.addAttribute("timestamp", transaction.getUpdatedAt());
                return "payment-success";
            } else {
                model.addAttribute("error", "Transaction not found");
                return "error-page";
            }
        } catch (Exception e) {
            logger.error("Error in paymentSuccess: ", e);
            model.addAttribute("error", e.getMessage());
            return "error-page";
        }
    }

    // ========== TEST ENDPOINT ==========
    @GetMapping("/test")
    @ResponseBody
    public String test() {
        return "✅ Payment Controller is WORKING!";
    }
}