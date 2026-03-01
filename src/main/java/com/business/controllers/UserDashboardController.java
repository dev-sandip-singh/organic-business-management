// package com.business.controllers;

// import java.util.List;
// import java.util.stream.Collectors;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Controller;
// import org.springframework.ui.Model;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestParam;

// import com.business.entities.Orders;
// import com.business.entities.Product;
// import com.business.entities.User;
// import com.business.services.OrderServices;
// import com.business.services.ProductServices;
// import com.business.services.UserServices;

// import jakarta.servlet.http.HttpSession;

// @Controller
// @RequestMapping("/user")
// public class UserDashboardController {

//     @Autowired
//     private ProductServices productServices;
    
//     @Autowired
//     private UserServices userServices;
    
//     @Autowired
//     private OrderServices orderServices;
    
//     // ===== 1️⃣ USER DASHBOARD HOME =====
//     @GetMapping("/dashboard")
//     public String userDashboard(HttpSession session, Model model) {
        
//         // Check if user is logged in
//         User user = (User) session.getAttribute("loggedInUser");
//         if (user == null) {
//             return "redirect:/login";
//         }
        
//         // Get fresh user data
//         User freshUser = userServices.getUser(user.getUId());
//         session.setAttribute("loggedInUser", freshUser);
        
//         // Get all products for browsing
//         List<Product> allProducts = productServices.getAllProducts();
        
//         // Get latest products (for recommendations)
//         List<Product> latestProducts = productServices.getLatestProducts();
        
//         // Get user's recent orders
//         List<Orders> userOrders = orderServices.getOrdersForUser(freshUser);
//         List<Orders> recentOrders = userOrders.stream()
//                 .sorted((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()))
//                 .limit(5)
//                 .collect(Collectors.toList());
        
//         model.addAttribute("user", freshUser);
//         model.addAttribute("products", allProducts);
//         model.addAttribute("latestProducts", latestProducts);
//         model.addAttribute("recentOrders", recentOrders);
//         model.addAttribute("totalOrders", userOrders.size());
        
//         return "UserDashboard";
//     }
    
//     // ===== 2️⃣ PRODUCT BROWSING - ALL PRODUCTS =====
//     @GetMapping("/products")
//     public String browseProducts(@RequestParam(value = "category", required = false) String category,
//                                 @RequestParam(value = "minPrice", required = false) Double minPrice,
//                                 @RequestParam(value = "maxPrice", required = false) Double maxPrice,
//                                 HttpSession session,
//                                 Model model) {
        
//         // Check login
//         if (session.getAttribute("loggedInUser") == null) {
//             return "redirect:/login";
//         }
        
//         List<Product> products;
        
//         // Filter by category or price
//         if (minPrice != null && maxPrice != null) {
//             products = productServices.getProductsByPriceRange(minPrice, maxPrice);
//         } else if (category != null && !category.isEmpty()) {
//             products = productServices.getProductsByCategory(category);
//         } else {
//             products = productServices.getAllProducts();
//         }
        
//         model.addAttribute("products", products);
//         model.addAttribute("totalProducts", products.size());
//         model.addAttribute("activeCategory", category);
//         model.addAttribute("minPrice", minPrice);
//         model.addAttribute("maxPrice", maxPrice);
        
//         return "UserProducts";
//     }
    
//     // ===== 🔴 REMOVED - DUPLICATE SEARCH METHOD =====
//     // @PostMapping("/products/search")  ❌ YEH HATAO
//     // public String searchProducts(...)
    
//     // ===== 3️⃣ PRODUCT DETAILS PAGE =====
//     @GetMapping("/product/{productId}")
//     public String productDetails(@PathVariable("productId") int productId, 
//                                 HttpSession session,
//                                 Model model) {
        
//         // Check login
//         if (session.getAttribute("loggedInUser") == null) {
//             return "redirect:/login";
//         }
        
//         Product product = productServices.getProduct(productId);
        
//         if (product == null) {
//             return "redirect:/user/products";
//         }
        
//         // Get related products
//         List<Product> relatedProducts = productServices.getRelatedProducts(product, 4);
        
//         model.addAttribute("product", product);
//         model.addAttribute("relatedProducts", relatedProducts);
        
//         return "ProductDetails";
//     }
    
//     // ===== 4️⃣ FILTER BY CATEGORY =====
//     @GetMapping("/products/category/{category}")
//     public String filterByCategory(@PathVariable("category") String category, 
//                                   HttpSession session,
//                                   Model model) {
        
//         // Check login
//         if (session.getAttribute("loggedInUser") == null) {
//             return "redirect:/login";
//         }
        
//         List<Product> products = productServices.getProductsByCategory(category);
        
//         model.addAttribute("products", products);
//         model.addAttribute("totalProducts", products.size());
//         model.addAttribute("activeCategory", category);
//         model.addAttribute("categoryName", category);
        
//         return "UserProducts";
//     }
    
//     // ===== 5️⃣ FILTER BY PRICE RANGE =====
//     @GetMapping("/products/price")
//     public String filterByPrice(@RequestParam("min") double min,
//                                @RequestParam("max") double max,
//                                HttpSession session,
//                                Model model) {
        
//         // Check login
//         if (session.getAttribute("loggedInUser") == null) {
//             return "redirect:/login";
//         }
        
//         List<Product> products = productServices.getProductsByPriceRange(min, max);
        
//         model.addAttribute("products", products);
//         model.addAttribute("totalProducts", products.size());
//         model.addAttribute("minPrice", min);
//         model.addAttribute("maxPrice", max);
        
//         return "UserProducts";
//     }
    
//     // ===== 6️⃣ MY ORDERS PAGE =====
//     @GetMapping("/my-orders")
//     public String myOrders(HttpSession session, Model model) {
        
//         User user = (User) session.getAttribute("loggedInUser");
//         if (user == null) {
//             return "redirect:/login";
//         }
        
//         User freshUser = userServices.getUser(user.getUId());
//         List<Orders> allOrders = orderServices.getOrdersForUser(freshUser);
        
//         model.addAttribute("orders", allOrders);
//         model.addAttribute("totalOrders", allOrders.size());
        
//         return "UserOrders";
//     }
// }