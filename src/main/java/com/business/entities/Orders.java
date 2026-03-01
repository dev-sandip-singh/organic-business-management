package com.business.entities;

import java.util.Date;

// JPA annotations import kar rahe hain
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

// @Entity annotation batata hai ki yeh class JPA entity hai
// Iska matlab yeh class database table se map hogi
@Entity
public class Orders
{
	// ========== PRIMARY KEY ==========
	// @Id annotation batata hai ki yeh field primary key hai
	@Id
	
	// @GeneratedValue automatically generate karta hai primary key ki value
	// GenerationType.IDENTITY means database ka auto-increment feature use hoga
	// 🔥 FIXED: AUTO → IDENTITY - MySQL ke liye better hai
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	
	// oId - Order ki unique identifier
	private int oId;
	
	// ========== ORDER DETAILS ==========
	// oName - Product ka naam jo order kiya gaya
	private String oName;
	
	// oPrice - Ek unit ki price
	private double oPrice;
	
	// oQuantity - Kitne units order kiye
	private int oQuantity;
	
	// ========== ORDER DATE ==========
	// @Temporal annotation date/time values ko format karne ke liye
	// TemporalType.TIMESTAMP means date + time both store hoga
	@Temporal(TemporalType.TIMESTAMP)
	
	// orderDate - Order kab kiya gaya
	private Date orderDate;
	
	// ========== TOTAL AMOUNT ==========
	// totalAmmout - Total amount (oPrice * oQuantity)
	// Spelling "Ammout" hai but code mein yahi use ho raha hai
	private double totalAmmout;
	
	// ===== 🔥 NEW: Order status for tracking =====
	// status - Order ki current status track karne ke liye
	// Default value "Pending" set ki gayi hai
	private String status = "Pending";  // Possible values: Pending, Processing, Shipped, Delivered, Cancelled
	
	// ========== MANY-TO-ONE RELATIONSHIP WITH USER ==========
	// @ManyToOne means ek user ke multiple orders ho sakte hain
	// @JoinColumn specifies foreign key column name in database
	// name = "user_id" means database mein "user_id" column hoga
	@ManyToOne
	@JoinColumn(name = "user_id")  // 🔥 FIXED: user_u_id → user_id (better naming)
	
	// user - Kaun sa user yeh order kiya
	private User user;
	
	// ===== 🔥 NEW: Product relationship =====
	// @ManyToOne means ek product ke multiple orders ho sakte hain
	// @JoinColumn(name = "product_id") means database mein "product_id" column hoga
	@ManyToOne
	@JoinColumn(name = "product_id")
	
	// product - Kaun sa product order kiya gaya
	private Product product;

	// ===== CONSTRUCTORS =====
	// Default constructor - JPA ke liye required hai
	public Orders() {
		// Order date automatically set karo current date se
		this.orderDate = new Date();
	}

	// ===== GETTERS AND SETTERS =====
	// Saare fields ke liye getter aur setter methods
	
	public int getoId() {
		return oId;
	}

	public void setoId(int oId) {
		this.oId = oId;
	}

	public String getoName() {
		return oName;
	}

	public void setoName(String oName) {
		this.oName = oName;
	}

	public double getoPrice() {
		return oPrice;
	}

	public void setoPrice(double oPrice) {
		this.oPrice = oPrice;
	}

	public int getoQuantity() {
		return oQuantity;
	}

	public void setoQuantity(int oQuantity) {
		this.oQuantity = oQuantity;
	}

	public Date getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(Date orderDate) {
		this.orderDate = orderDate;
	}

	public double getTotalAmmout() {
		return totalAmmout;
	}

	public void setTotalAmmout(double totalAmmout) {
		this.totalAmmout = totalAmmout;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}

	// ========== TO STRING METHOD ==========
	// Object ko string representation mein convert karne ke liye
	// Debugging ke liye useful hai
	@Override
	public String toString() {
		return "Orders [oId=" + oId + ", oName=" + oName + ", oPrice=" + oPrice + 
			   ", oQuantity=" + oQuantity + ", orderDate=" + orderDate + 
			   ", totalAmmout=" + totalAmmout + ", status=" + status + "]";
	}
}