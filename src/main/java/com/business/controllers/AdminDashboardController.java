package com.business.controllers;

import com.business.entities.Orders;
import com.business.services.OrderServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

// Yeh naya controller sirf admin dashboard ke liye hai
// Purane AdminController ko koi effect nahi hoga
@Controller
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private OrderServices orderServices;

    @GetMapping
    public String adminDashboard(Model model) {
        // Saare orders fetch karo sorted by date (newest first)
        List<Orders> allOrders = orderServices.getAllOrdersSortedByDate();
        
        // Statistics calculate karo
        long totalOrders = allOrders.size();
        long pendingOrders = allOrders.stream()
                .filter(o -> "Pending".equals(o.getStatus()))
                .count();
        long deliveredOrders = allOrders.stream()
                .filter(o -> "Delivered".equals(o.getStatus()))
                .count();
        double totalRevenue = allOrders.stream()
                .mapToDouble(Orders::getTotalAmmout)
                .sum();
        
        // Model mein saari data add karo
        model.addAttribute("orders", allOrders);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("deliveredOrders", deliveredOrders);
        model.addAttribute("totalRevenue", totalRevenue);
        
        return "AdminDashboard";
    }
}