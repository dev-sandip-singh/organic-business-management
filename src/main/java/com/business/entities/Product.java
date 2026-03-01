package com.business.entities;

import java.util.Date;
import java.util.List;  // 🔥 IMPORT ADD KARO

import jakarta.persistence.CascadeType;  // 🔥 IMPORT ADD KARO
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;  // 🔥 IMPORT ADD KARO
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@Entity
public class Product
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int pid;
	
	private String pname;
	private double pprice;
	private String pdescription;
	private String category;
	private boolean inStock = true;
	private boolean organic = true;
	
	@Column(name = "image_path", length = 500)
	private String imagePath;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "created_date", updatable = false)
	private Date createdDate;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "updated_date")
	private Date updatedDate;
	
	// ===== 🔥🔥🔥 ADD ORDERS RELATIONSHIP =====
	// @OneToMany - Ek product ke multiple orders ho sakte hain
	// mappedBy = "product" - Orders entity mein "product" field se map karo
	// cascade = CascadeType.REMOVE - Product delete hoga to uske orders bhi delete honge
	@OneToMany(mappedBy = "product", cascade = CascadeType.REMOVE)
	private List<Orders> orders;

	// ========== CONSTRUCTORS ==========
	public Product() {
		this.createdDate = new Date();
		this.updatedDate = new Date();
	}

	// ===== GETTERS AND SETTERS =====
	public int getPid() {
		return pid;
	}

	public void setPid(int pid) {
		this.pid = pid;
	}

	public String getPname() {
		return pname;
	}

	public void setPname(String pname) {
		this.pname = pname;
	}

	public double getPprice() {
		return pprice;
	}

	public void setPprice(double pprice) {
		this.pprice = pprice;
	}

	public String getPdescription() {
		return pdescription;
	}

	public void setPdescription(String pdescription) {
		this.pdescription = pdescription;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public boolean isInStock() {
		return inStock;
	}

	public void setInStock(boolean inStock) {
		this.inStock = inStock;
	}

	public boolean isOrganic() {
		return organic;
	}

	public void setOrganic(boolean organic) {
		this.organic = organic;
	}

	public String getImagePath() {
		return imagePath;
	}

	public void setImagePath(String imagePath) {
		this.imagePath = imagePath;
	}

	public Date getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}

	public Date getUpdatedDate() {
		return updatedDate;
	}

	public void setUpdatedDate(Date updatedDate) {
		this.updatedDate = updatedDate;
	}
	
	// ===== 🔥🔥🔥 ADD GETTER AND SETTER FOR ORDERS =====
	public List<Orders> getOrders() {
		return orders;
	}

	public void setOrders(List<Orders> orders) {
		this.orders = orders;
	}

	// ========== JPA LIFE CYCLE METHODS ==========
	@PrePersist
	protected void onCreate() {
		this.createdDate = new Date();
		this.updatedDate = new Date();
	}

	@PreUpdate
	protected void onUpdate() {
		this.updatedDate = new Date();
	}

	public boolean hasImage() {
		return this.imagePath != null && !this.imagePath.isEmpty();
	}

	@Override
	public String toString() {
		return "Product [pid=" + pid + ", pname=" + pname + ", pprice=" + pprice + 
			   ", category=" + category + ", inStock=" + inStock + "]";
	}
}