package com.business.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.business.entities.Product;

public interface ProductRepository extends JpaRepository<Product, Integer>
{
	// Find product by name (exact match)
	Product findByPname(String pname);
	
	// Find top 5 latest products
	List<Product> findTop5ByOrderByPidDesc();
	
	// Find all products sorted by ID desc
	List<Product> findAllByOrderByPidDesc();
	
	// ===== 🔥 CATEGORY FILTERS =====
	List<Product> findByCategory(String category);
	List<Product> findByCategoryAndInStockTrue(String category);
	
	// ===== 🔥 PRICE FILTERS =====
	List<Product> findByPpriceBetween(double min, double max);
	List<Product> findByCategoryAndPpriceBetween(String category, double min, double max);
	
	// ===== 🔥 SEARCH =====
	@Query("SELECT p FROM Product p WHERE LOWER(p.pname) LIKE LOWER(CONCAT('%', :keyword, '%'))")
	List<Product> searchProducts(@Param("keyword") String keyword);
	
	// Find products by name containing (case insensitive)
	List<Product> findByPnameContainingIgnoreCase(String name);
	
	// ===== 🔥 STOCK & ORGANIC FILTERS =====
	List<Product> findByInStockTrue();
	List<Product> findByOrganicTrue();
	List<Product> findByCategoryAndOrganicTrue(String category);
	
	// ===== 🔥 SORTING =====
	List<Product> findTop6ByOrderByPpriceAsc();
	List<Product> findTop6ByOrderByPpriceDesc();
	
	// ===== 🔥 COMBINATION FILTERS =====
	List<Product> findByInStockTrueAndOrganicTrue();
	List<Product> findByCategoryAndInStockTrueAndOrganicTrue(String category);
	List<Product> findByPpriceBetweenAndInStockTrue(double min, double max);
	
	// ===== 🔥 COUNT METHODS =====
	long countByCategory(String category);
	long countByInStockTrue();
	long countByOrganicTrue();
}