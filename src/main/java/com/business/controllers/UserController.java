package com.business.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.business.entities.Orders;
import com.business.entities.Product;
import com.business.entities.User;
import com.business.services.EmailService;
import com.business.services.OrderServices;
import com.business.services.ProductServices;
import com.business.services.UserServices;

import jakarta.servlet.http.HttpSession;

// Yeh controller user-specific saare requests handle karta hai
// @RequestMapping("/user") means saare methods "/user" ke baad aane wale URLs par map honge
@Controller
@RequestMapping("/user")
public class UserController {

    // ========== DEPENDENCY INJECTIONS ==========
    // @Autowired se Spring automatically saari services inject karega
    
    // Product-related business logic ke liye service
    @Autowired
    private ProductServices productServices;

    // Order-related business logic ke liye service
    @Autowired
    private OrderServices orderServices;

    // User-related business logic ke liye service
    @Autowired
    private UserServices userServices;
    
    // Email bhejne ke liye service
    @Autowired
    private EmailService emailService;

    // ========== 1️⃣ USER DASHBOARD ==========
    // Yeh method user dashboard page display karta hai
    // @GetMapping("/dashboard") means "/user/dashboard" URL par GET request handle karega
    @GetMapping("/dashboard")
    public String userDashboard(HttpSession session, Model model) {
        
        // Check if user is logged in - session se loggedInUser attribute check karo
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            // Agar user logged in nahi hai to login page par redirect karo
            return "redirect:/login";
        }

        // Get fresh user data from database - latest data fetch karo
        User freshUser = userServices.getUser(loggedInUser.getUId());
        if (freshUser == null) {
            // Agar user database mein nahi mila to session invalidate karo aur login par bhejo
            session.invalidate();
            return "redirect:/login";
        }
        
        // Update session with fresh data - session mein latest user data set karo
        session.setAttribute("loggedInUser", freshUser);

        // 1️⃣ GET ALL PRODUCTS - saare products fetch karo
        List<Product> allProducts = productServices.getAllProducts();
        model.addAttribute("products", allProducts);
        model.addAttribute("totalProducts", allProducts.size()); // Total count
        
        // 2️⃣ GET LATEST PRODUCTS - naye products fetch karo (recently added)
        List<Product> latestProducts = productServices.getLatestProducts();
        model.addAttribute("latestProducts", latestProducts);

        // 3️⃣ USER DETAILS - user ki details model mein add karo
        model.addAttribute("user", freshUser);
        model.addAttribute("name", freshUser.getUname());

        // 4️⃣ GET USER ORDERS - user ke saare orders fetch karo
        List<Orders> userOrders = orderServices.getOrdersForUser(freshUser);
        model.addAttribute("orders", userOrders);
        model.addAttribute("totalOrders", userOrders.size());
        
        // 5️⃣ GET RECENT ORDERS (Last 5) - latest 5 orders fetch karo
        List<Orders> recentOrders = userOrders.stream()
                .sorted((o1, o2) -> {
                    // Date ke hisaab se sorting (newest first)
                    if (o1.getOrderDate() == null) return 1;
                    if (o2.getOrderDate() == null) return -1;
                    return o2.getOrderDate().compareTo(o1.getOrderDate());
                })
                .limit(5) // Sirf 5 orders
                .collect(Collectors.toList());
        model.addAttribute("recentOrders", recentOrders);
        
        // 6️⃣ CALCULATE STATISTICS - user ke orders ke statistics calculate karo
        // Total spent calculate karo
        double totalSpent = userOrders.stream()
                .mapToDouble(Orders::getTotalAmmout) // Har order ka total amount
                .sum(); // Sabka sum
        model.addAttribute("totalSpent", totalSpent);
        
        // Pending orders count karo
        long pendingOrders = userOrders.stream()
                .filter(o -> o.getStatus() != null && 
                      (o.getStatus().equalsIgnoreCase("Pending") || 
                       o.getStatus().equalsIgnoreCase("Processing")))
                .count();
        model.addAttribute("pendingOrders", pendingOrders);
        
        // Delivered orders count karo
        long deliveredOrders = userOrders.stream()
                .filter(o -> o.getStatus() != null && o.getStatus().equalsIgnoreCase("Delivered"))
                .count();
        model.addAttribute("deliveredOrders", deliveredOrders);

        // 7️⃣ DEBUG PRINTS - console mein debug information print karo
        System.out.println("=================================");
        System.out.println("✅ DASHBOARD LOADED");
        System.out.println("User: " + freshUser.getUname());
        System.out.println("Total Products: " + allProducts.size());
        System.out.println("Total Orders: " + userOrders.size());
        System.out.println("Recent Orders: " + recentOrders.size());
        System.out.println("Pending Orders: " + pendingOrders);
        System.out.println("Delivered Orders: " + deliveredOrders);
        System.out.println("Total Spent: ₹" + totalSpent);
        System.out.println("=================================");

        // UserDashboard.html view return karo
        return "UserDashboard";
    }

    // ========== 2️⃣ ALL PRODUCTS PAGE ==========
    // Yeh method user ke liye saare products display karta hai
    @GetMapping("/products")
    public String allProducts(Model model, HttpSession session) {
        
        // Check login status
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }
        
        // Saare products fetch karo
        List<Product> products = productServices.getAllProducts();
        model.addAttribute("products", products);
        model.addAttribute("totalProducts", products.size());
        
        // UserProducts.html view return karo
        return "UserProducts";
    }

    // ========== 3️⃣ PRODUCT DETAILS ==========
    // Yeh method single product ki details display karta hai
    @GetMapping("/product/{id}")
    public String productDetails(@PathVariable int id, Model model, HttpSession session) {
        
        // Check login status
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }
        
        // Product fetch karo ID se
        Product product = productServices.getProduct(id);
        if (product == null) {
            // Agar product nahi mila to products page par redirect
            return "redirect:/user/products";
        }
        
        model.addAttribute("product", product);
        
        // Get related products - similar products dikhane ke liye
        List<Product> relatedProducts = productServices.getRelatedProducts(product, 4);
        model.addAttribute("relatedProducts", relatedProducts);
        
        // ProductDetails.html view return karo
        return "ProductDetails";
    }

    // ========== 4️⃣ BUY PRODUCT - WITH EMAIL ==========
    // Yeh method product purchase handle karta hai
    @PostMapping("/buy")
    public String buyProduct(@RequestParam int productId,  // Form se product ID
                            @RequestParam int quantity,     // Form se quantity
                            HttpSession session,
                            Model model) {
        
        // Check login status
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        // Product fetch karo
        Product product = productServices.getProduct(productId);
        if (product == null) {
            return "redirect:/user/products";
        }
        
        // Check stock - product available hai ya nahi
        if (!product.isInStock()) {
            model.addAttribute("error", "Product is out of stock!");
            return "redirect:/user/product/" + productId;
        }
        
        try {
            // ===== CREATE ORDER =====
            Orders order = new Orders();
            order.setUser(user);                                   // User set karo
            order.setProduct(product);                             // Product set karo
            order.setoName(product.getPname());                    // Product name
            order.setoPrice(product.getPprice());                  // Price per unit
            order.setoQuantity(quantity);                          // Quantity
            order.setTotalAmmout(product.getPprice() * quantity);  // Total amount
            order.setOrderDate(new java.util.Date());              // Current date
            order.setStatus("Pending");                             // Default status

            // Save order to database
            Orders savedOrder = orderServices.saveOrder(order);
            
            System.out.println("✅ ORDER CREATED - ID: " + savedOrder.getoId() + 
                             " for User: " + user.getUname());

            // 🔥 SEND EMAIL USING EmailService
            try {
                emailService.sendOrderConfirmation(
                    user.getUemail(),                    // to - user ka email
                    user.getUname(),                      // userName - user ka naam
                    product.getPname(),                   // productName - product ka naam
                    quantity,                              // quantity - quantity
                    product.getPprice() * quantity,       // totalAmount - total amount
                    String.valueOf(savedOrder.getoId())    // orderId - order ID
                );
                System.out.println("✅ Order confirmation email sent to: " + user.getUemail());
                
                // Add success message
                model.addAttribute("emailSuccess", "Check your email for confirmation!");
                
            } catch (Exception e) {
                // Email fail hui to bhi order successful rahega
                System.err.println("❌ Email failed but order created: " + e.getMessage());
                model.addAttribute("emailWarning", "Order placed but email could not be sent.");
            }

            model.addAttribute("orderSuccess", "Order placed successfully!");
            
        } catch (Exception e) {
            // Order creation failed
            System.err.println("❌ Order creation failed: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Failed to place order: " + e.getMessage());
            return "redirect:/user/product/" + productId;
        }

        // Redirect to orders page
        return "redirect:/user/orders";
    }

    // ========== 5️⃣ ORDER HISTORY ==========
    // Yeh method user ke order history display karta hai
    @GetMapping("/orders")
    public String orderHistory(@RequestParam(required = false) String status,  // Optional status filter
                              HttpSession session,
                              Model model) {
        
        // Check login status
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        // Get fresh user data
        User freshUser = userServices.getUser(user.getUId());
        List<Orders> allOrders = orderServices.getOrdersForUser(freshUser);
        List<Orders> filteredOrders = allOrders;

        // Filter by status if provided (Pending, Delivered, etc.)
        if (status != null && !status.isEmpty()) {
            filteredOrders = filteredOrders.stream()
                    .filter(o -> o.getStatus() != null && o.getStatus().equalsIgnoreCase(status))
                    .collect(Collectors.toList());
        }

        // Sort by date (newest first)
        filteredOrders = filteredOrders.stream()
                .sorted((o1, o2) -> {
                    if (o1.getOrderDate() == null) return 1;
                    if (o2.getOrderDate() == null) return -1;
                    return o2.getOrderDate().compareTo(o1.getOrderDate());
                })
                .collect(Collectors.toList());

        // Calculate statistics
        double totalSpent = filteredOrders.stream()
                .mapToDouble(Orders::getTotalAmmout)
                .sum();
        
        long pendingCount = filteredOrders.stream()
                .filter(o -> o.getStatus() != null && 
                      (o.getStatus().equalsIgnoreCase("Pending") || 
                       o.getStatus().equalsIgnoreCase("Processing")))
                .count();
        
        long deliveredCount = filteredOrders.stream()
                .filter(o -> o.getStatus() != null && o.getStatus().equalsIgnoreCase("Delivered"))
                .count();

        // Model mein attributes add karo
        model.addAttribute("orders", filteredOrders);
        model.addAttribute("totalOrders", filteredOrders.size());
        model.addAttribute("totalSpent", totalSpent);
        model.addAttribute("pendingOrders", pendingCount);
        model.addAttribute("deliveredOrders", deliveredCount);
        model.addAttribute("selectedStatus", status);
        
        System.out.println("📦 Orders page - User: " + freshUser.getUname() + 
                         ", Orders: " + filteredOrders.size());
        
        // UserOrders.html view return karo
        return "UserOrders";
    }

    // ========== 6️⃣ SEARCH PRODUCTS ==========
    // Yeh method products search karta hai
    @PostMapping("/products/search")
    public String searchProducts(@RequestParam String keyword,  // Search keyword
                                Model model,
                                HttpSession session) {
        
        // Check login status
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        // Products search karo by name
        List<Product> products = productServices.searchProductsByName(keyword);
        
        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        model.addAttribute("totalProducts", products.size());
        model.addAttribute("isSearchResult", true); // Flag for search results
        
        System.out.println("🔍 Search: '" + keyword + "' found " + products.size() + " products");
        
        return "UserProducts";
    }

    // ========== 7️⃣ TRACK ORDER ==========
    // Yeh method order tracking page display karta hai
    @GetMapping("/order/track/{orderId}")
    public String trackOrder(@PathVariable int orderId,  // Order ID from URL
                            HttpSession session,
                            Model model) {
        
        // Check login status
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        
        // Order fetch karo
        Orders order = orderServices.getOrder(orderId);
        
        // Security check - order belongs to this user? (authorization)
        if (order == null || order.getUser().getUId() != user.getUId()) {
            System.out.println("❌ Unauthorized access attempt to order: " + orderId);
            return "redirect:/user/orders";
        }
        
        model.addAttribute("order", order);
        
        // Calculate estimated delivery (order date + 5 days)
        if (order.getOrderDate() != null) {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(order.getOrderDate());
            cal.add(java.util.Calendar.DAY_OF_MONTH, 5); // 5 days delivery
            model.addAttribute("estimatedDelivery", cal.getTime());
        }
        
        // TrackOrder.html view return karo
        return "TrackOrder";
    }
    
    // ========== 8️⃣ VIEW SINGLE ORDER ==========
    // Yeh method single order ki details display karta hai
    @GetMapping("/order/{orderId}")
    public String viewOrder(@PathVariable int orderId,
                           HttpSession session,
                           Model model) {
        
        // Check login status
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        
        // Order fetch karo
        Orders order = orderServices.getOrder(orderId);
        
        // Security check - order belongs to this user?
        if (order == null || order.getUser().getUId() != user.getUId()) {
            return "redirect:/user/orders";
        }
        
        model.addAttribute("order", order);
        
        // OrderDetails.html view return karo
        return "OrderDetails";
    }
    
    // ========== 9️⃣ USER PROFILE ==========
    // Yeh method user profile page display karta hai
    @GetMapping("/profile")
    public String userProfile(HttpSession session, Model model) {
        
        // Check login status
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        
        // Fresh user data fetch karo
        User freshUser = userServices.getUser(user.getUId());
        model.addAttribute("user", freshUser);
        
        // Get order statistics for profile
        List<Orders> userOrders = orderServices.getOrdersForUser(freshUser);
        model.addAttribute("totalOrders", userOrders.size());
        
        double totalSpent = userOrders.stream()
                .mapToDouble(Orders::getTotalAmmout)
                .sum();
        model.addAttribute("totalSpent", totalSpent);
        
        // UserProfile.html view return karo
        return "UserProfile";
    }
    
    // ========== 🔟 FILTER ORDERS BY DATE ==========
    // Yeh method orders ko date ke hisaab se filter karta hai
    @GetMapping("/orders/filter")
    public String filterOrdersByDate(@RequestParam String period,  // today, week, month
                                    HttpSession session,
                                    Model model) {
        
        // Check login status
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        // Fresh user data
        User freshUser = userServices.getUser(user.getUId());
        List<Orders> allOrders = orderServices.getOrdersForUser(freshUser);
        
        java.util.Date now = new java.util.Date();
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(now);
        
        // Apply date filter based on period
        if ("today".equals(period)) {
            // Aaj ke orders - midnight se abhi tak
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            cal.set(java.util.Calendar.MINUTE, 0);
            cal.set(java.util.Calendar.SECOND, 0);
            java.util.Date startOfDay = cal.getTime();
            
            allOrders = allOrders.stream()
                    .filter(o -> o.getOrderDate() != null && !o.getOrderDate().before(startOfDay))
                    .collect(Collectors.toList());
            model.addAttribute("filterLabel", "Today");
                    
        } else if ("week".equals(period)) {
            // Last 7 days ke orders
            cal.add(java.util.Calendar.DAY_OF_MONTH, -7);
            java.util.Date weekAgo = cal.getTime();
            
            allOrders = allOrders.stream()
                    .filter(o -> o.getOrderDate() != null && !o.getOrderDate().before(weekAgo))
                    .collect(Collectors.toList());
            model.addAttribute("filterLabel", "Last 7 Days");
                    
        } else if ("month".equals(period)) {
            // Last 30 days ke orders
            cal.add(java.util.Calendar.MONTH, -1);
            java.util.Date monthAgo = cal.getTime();
            
            allOrders = allOrders.stream()
                    .filter(o -> o.getOrderDate() != null && !o.getOrderDate().before(monthAgo))
                    .collect(Collectors.toList());
            model.addAttribute("filterLabel", "Last 30 Days");
        }

        model.addAttribute("orders", allOrders);
        model.addAttribute("totalOrders", allOrders.size());
        model.addAttribute("activeFilter", period);
        
        return "UserOrders";
    }
    
    // ========== 1️⃣1️⃣ TEST EMAIL ENDPOINT ==========
    // Yeh method email testing ke liye hai (development purpose)
    @GetMapping("/test-email")
    @ResponseBody
    public String testEmail(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "❌ Please login first!";
        }
        
        try {
            emailService.sendWelcomeEmail(user.getUemail(), user.getUname());
            return "✅ Test email sent to: " + user.getUemail();
        } catch (Exception e) {
            return "❌ Failed: " + e.getMessage();
        }
    }
    
    // ========== 1️⃣2️⃣ FORCE EMAIL TEST ==========
    // Yeh method force email test ke liye (development purpose)
    @GetMapping("/force-email-test")
    @ResponseBody
    public String forceEmailTest(HttpSession session) {
        try {
            // Simple mail message create karo
            org.springframework.mail.SimpleMailMessage message = new org.springframework.mail.SimpleMailMessage();
            message.setTo("hellosandip404@gmail.com");  // Change to your email
            message.setSubject("🔧 Pavan Tea - Force Test Email");
            message.setText("If you receive this, email configuration is working perfectly!\n\nSent from Pavan Tea Application");
            message.setFrom("hellosandip404@gmail.com");
            
            emailService.sendEmail("hellosandip404@gmail.com", "Force Test", "Test message");
            return "✅ Force email test sent!";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }
    
    // ========== 1️⃣3️⃣ CHECK SESSION ==========
    // Yeh method session check karne ke liye (debugging purpose)
    @GetMapping("/check-session")
    @ResponseBody
    public String checkSession(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "❌ No user in session";
        }
        return "✅ User: " + user.getUname() + " (ID: " + user.getUId() + ")";
    }

    // ========== 1️⃣4️⃣ FORCE ORDER CREATE (TESTING) ==========
    // Yeh method forcefully order create karne ke liye (testing purpose)
    @GetMapping("/force-order")
    @ResponseBody
    public String forceOrder(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "❌ Please login first!";
        }
        
        try {
            // Get first product from database
            List<Product> products = productServices.getAllProducts();
            if (products.isEmpty()) {
                return "❌ No products found in database!";
            }
            Product product = products.get(0); // First product
            
            // Create order
            Orders order = new Orders();
            order.setUser(user);
            order.setProduct(product);
            order.setoName(product.getPname());
            order.setoPrice(product.getPprice());
            order.setoQuantity(1);
            order.setTotalAmmout(product.getPprice());
            order.setOrderDate(new java.util.Date());
            order.setStatus("Pending");
            
            // Save order
            Orders savedOrder = orderServices.saveOrder(order);
            
            // Send email
            try {
                emailService.sendOrderConfirmation(
                    user.getUemail(),
                    user.getUname(),
                    product.getPname(),
                    1,
                    product.getPprice(),
                    String.valueOf(savedOrder.getoId())
                );
                return "✅ Order created with ID: " + savedOrder.getoId() + " and email sent!";
            } catch (Exception e) {
                return "✅ Order created with ID: " + savedOrder.getoId() + " but email failed: " + e.getMessage();
            }
            
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }
}