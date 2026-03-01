package com.business.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.business.entities.Orders;
import com.business.entities.User;
import com.business.repositories.OrderRepository;

// @Service annotation batata hai ki yeh class Spring Service hai
// Order-related saari business logic yahan handle hoti hai
@Service
public class OrderServices
{
	// @Autowired se Spring automatically OrderRepository inject karega
	// Repository database operations ke liye use hoti hai
	@Autowired
	private OrderRepository orderRepository;

	// ========== GET ALL ORDERS ==========
	// Yeh method saare orders ki list return karta hai
	public List<Orders> getOrders()
	{
		// orderRepository.findAll() - database se saare order records fetch karta hai
		return this.orderRepository.findAll();
	}
	
	// ========== SAVE ORDER ==========
	// Yeh method naya order save karta hai
	// Returns the saved order with generated ID
	public Orders saveOrder(Orders order)
	{
		// orderRepository.save() - order object ko database mein save karta hai
		// Agar order mein ID nahi hai to naya record banega
		// Agar ID hai to update hoga
		return this.orderRepository.save(order);
	}
	
	// ========== UPDATE ORDER ==========
	// Yeh method existing order ko update karta hai
	public void updateOrder(int id, Orders order)
	{
		// Order mein ID set karo taaki update ho (naya record na bane)
		order.setoId(id);
		// Save method update karega because ID already exists
		this.orderRepository.save(order);
	}
	
	// ========== DELETE ORDER ==========
	// Yeh method order ko delete karta hai
	public void deleteOrder(int id)
	{
		// ID ke basis par order delete karo
		this.orderRepository.deleteById(id);
	}
	
	// ========== GET ORDERS BY USER ==========
	// Yeh method specific user ke saare orders fetch karta hai
	public List<Orders> getOrdersForUser(User user)
	{
		// Custom repository method use kar rahe hain
		return this.orderRepository.findOrdersByUser(user);
	}
	
	// ========== GET ORDER BY ID ==========
	// Yeh method ID ke basis par order fetch karta hai
	public Orders getOrder(int id)
	{
		// findById() optional return karta hai
		Optional<Orders> optional = this.orderRepository.findById(id);
		// Agar order mila to return karo, nahi to null
		return optional.orElse(null);
	}
	
	// ========== GET RECENT ORDERS BY USER (LAST 5) ==========
	// Yeh method user ke recent orders fetch karta hai (limit ke saath)
	public List<Orders> getRecentOrdersByUser(User user, int limit)
	{
		// Pehle user ke saare orders fetch karo
		List<Orders> allOrders = this.orderRepository.findOrdersByUser(user);
		
		// Sort by date descending (newest first)
		// Compare method: o2.getOrderDate() - o1.getOrderDate() = newest first
		allOrders.sort((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()));
		
		// Return limited number of orders using stream
		// limit() method sirf specified number of orders return karega
		return allOrders.stream().limit(limit).collect(Collectors.toList());
	}
	
	// ========== GET ORDERS BY STATUS ==========
	// Yeh method status ke basis par orders filter karta hai
	// Status: Pending, Processing, Shipped, Delivered, Cancelled
	public List<Orders> getOrdersByStatus(String status)
	{
		return this.orderRepository.findByStatus(status);
	}
	
	// ========== GET ORDERS BY USER AND STATUS ==========
	// Yeh method user aur status dono ke basis par orders filter karta hai
	public List<Orders> getOrdersByUserAndStatus(User user, String status)
	{
		return this.orderRepository.findByUserAndStatus(user, status);
	}
	
	// ========== GET TODAY'S ORDERS ==========
	// Yeh method aaj ke orders fetch karta hai
	public List<Orders> getTodaysOrders()
	{
		return this.orderRepository.findTodaysOrders();
	}
	
	// ========== GET ORDERS BY DATE RANGE ==========
	// Yeh method do dates ke beech ke orders fetch karta hai
	public List<Orders> getOrdersByDateRange(java.util.Date startDate, java.util.Date endDate)
	{
		return this.orderRepository.findByOrderDateBetween(startDate, endDate);
	}
	
	// ========== COUNT TOTAL ORDERS ==========
	// Yeh method total orders ki count return karta hai
	public long countTotalOrders()
	{
		return this.orderRepository.count(); // Database se count fetch karo
	}
	
	// ========== COUNT ORDERS BY USER ==========
	// Yeh method specific user ke total orders count karta hai
	public long countOrdersByUser(User user)
	{
		return this.orderRepository.countByUser(user);
	}
	
	// ========== CALCULATE TOTAL REVENUE ==========
	// Yeh method total revenue calculate karta hai (saare orders ka sum)
	public double calculateTotalRevenue()
	{
		// Saare orders fetch karo
		List<Orders> allOrders = this.orderRepository.findAll();
		
		// Stream API use karke totalAmount ka sum nikaalo
		return allOrders.stream()
				.mapToDouble(Orders::getTotalAmmout) // Har order ka totalAmount
				.sum(); // Sabka sum
	}
	
	// ========== CALCULATE USER'S TOTAL SPENT ==========
	// Yeh method specific user ke total kharch calculate karta hai
	public double calculateUserTotalSpent(User user)
	{
		// User ke saare orders fetch karo
		List<Orders> userOrders = this.orderRepository.findOrdersByUser(user);
		
		// Stream API use karke totalAmount ka sum nikaalo
		return userOrders.stream()
				.mapToDouble(Orders::getTotalAmmout) // Har order ka totalAmount
				.sum(); // Sabka sum
	}
	
	// ===== GET ALL ORDERS SORTED BY DATE =====
	// Yeh method admin dashboard ke liye saare orders fetch karta hai (newest first)
	public List<Orders> getAllOrdersSortedByDate()
	{
		// Repository ke naye method ka use
		return this.orderRepository.findAllByOrderByOrderDateDesc();
	}
	
	// ===== 🔥 NEW METHOD - GET ORDERS BY PRODUCT ID =====
	// Yeh method specific product ke saare orders fetch karta hai
	// Product delete karne se pehle check karne ke liye use hoga
	public List<Orders> getOrdersByProductId(int productId)
	{
		return this.orderRepository.findByProductPid(productId);
	}
}