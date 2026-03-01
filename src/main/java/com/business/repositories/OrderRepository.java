package com.business.repositories;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.business.entities.Orders;
import com.business.entities.User;
import com.business.entities.Product;

public interface OrderRepository extends JpaRepository<Orders, Integer>
{
	// Find orders by user
	List<Orders> findOrdersByUser(User user);
	
	// Find orders by user and status
	List<Orders> findByUserAndStatus(User user, String status);
	
	// Find orders by user and product
	List<Orders> findByUserAndProduct(User user, Product product);
	
	// Find today's orders
	@Query("SELECT o FROM Orders o WHERE DATE(o.orderDate) = CURRENT_DATE")
	List<Orders> findTodaysOrders();
	
	// Find orders between dates
	List<Orders> findByOrderDateBetween(Date startDate, Date endDate);
	
	// Count orders by user
	long countByUser(User user);

	// Find orders by user
    List<Orders> findByUser(User user);
    
    // Find orders by user ID
    @Query("SELECT o FROM Orders o WHERE o.user.id = :userId")
    List<Orders> findByUserId(@Param("userId") int userId);
    
    // Find recent orders by user (ordered by date)
    @Query("SELECT o FROM Orders o WHERE o.user.id = :userId ORDER BY o.orderDate DESC")
    List<Orders> findRecentOrdersByUserId(@Param("userId") int userId);
    
    // Find orders by status
    List<Orders> findByStatus(String status);
    
    // Count orders by user
    @Query("SELECT COUNT(o) FROM Orders o WHERE o.user.id = :userId")
    long countByUserId(@Param("userId") int userId);
    
    // Get all orders sorted by date (newest first)
    List<Orders> findAllByOrderByOrderDateDesc();
    
    // ===== 🔥🔥🔥 NEW METHOD - Find orders by product ID =====
    // Yeh method specific product ke saare orders fetch karega
    // Product delete karne se pehle check karne ke liye use hoga
    @Query("SELECT o FROM Orders o WHERE o.product.pid = :productId")
    List<Orders> findByProductPid(@Param("productId") int productId);
    
    // ===== 🔥 NEW METHOD - Find orders by product ID with status =====
    @Query("SELECT o FROM Orders o WHERE o.product.pid = :productId AND o.status = :status")
    List<Orders> findByProductPidAndStatus(@Param("productId") int productId, @Param("status") String status);
    
    // ===== 🔥 NEW METHOD - Count orders by product ID =====
    @Query("SELECT COUNT(o) FROM Orders o WHERE o.product.pid = :productId")
    long countByProductPid(@Param("productId") int productId);
}