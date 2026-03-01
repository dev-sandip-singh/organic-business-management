package com.business.controllers;

import java.io.IOException;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.business.basiclogics.Logic;
import com.business.entities.Admin;
import com.business.entities.Orders;
import com.business.entities.Product;
import com.business.entities.User;
import com.business.entities.PaymentTransaction;  // 🔥 ADD THIS IMPORT
import com.business.loginCredentials.UserLogin;
import com.business.services.AdminServices;
import com.business.services.OrderServices;
import com.business.services.ProductServices;
import com.business.services.UserServices;
import com.business.repositories.PaymentTransactionRepository;  // 🔥 ADD THIS IMPORT

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {
	
	@Autowired
	private UserServices userServices;
	
	@Autowired
	private AdminServices adminServices;
	
	@Autowired
	private ProductServices productServices;	
	
	@Autowired
	private OrderServices orderServices;
	
	// 🔥 ADD PAYMENT REPOSITORY
	@Autowired
	private PaymentTransactionRepository paymentRepository;

	// ========== ADMIN LOGIN ==========
	@PostMapping("/adminLogin")
	public String adminLogin(
			@RequestParam String email,
			@RequestParam String password,
			RedirectAttributes redirectAttributes,
			HttpSession session,
			Model model) {
		
		if (adminServices.validateAdminCredentials(email, password)) {
			redirectAttributes.addFlashAttribute("success", "✅ Admin Login Successful! Welcome back.");
			return "redirect:/admin/services";
		} else {
			model.addAttribute("error", "❌ Invalid email or password");
			return "Login";
		}
	}

	// ========== USER LOGIN ==========
	@PostMapping("/userlogin")
	public String userLogin(@ModelAttribute("userLogin") UserLogin login, 
						   HttpSession session,
						   RedirectAttributes redirectAttributes,
						   Model model) {
		try {
			String email = login.getUserEmail();
			String password = login.getUserPassword();
			
			System.out.println("========== LOGIN DEBUG ==========");
			System.out.println("Email entered: '" + email + "'");
			System.out.println("Password entered: '" + password + "'");
			
			if(email == null || password == null || email.isEmpty() || password.isEmpty()) {
				model.addAttribute("error2", "❌ Email and password are required");
				return "Login";
			}
			
			User user = this.userServices.getUserByEmail(email);
			System.out.println("User from DB: " + user);
			
			if(user == null) {
				System.out.println("❌ NO USER FOUND!");
				model.addAttribute("error2", "❌ Email not registered");
				return "Login";
			}
			
			System.out.println("DB Email: '" + user.getUemail() + "'");
			System.out.println("DB Password: '" + user.getUpassword() + "'");
			System.out.println("Password match: " + user.getUpassword().equals(password));
			
			if(user.getUpassword().equals(password)) {
				
				session.setAttribute("loggedInUser", user);
				session.setAttribute("userEmail", email);
				session.setAttribute("userId", user.getUId());
				
				System.out.println("✅ LOGIN SUCCESSFUL! Redirecting to user dashboard...");
				
				redirectAttributes.addFlashAttribute("userSuccess", "✅ Login Successful! Welcome back, " + user.getUname() + "!");
				
				return "redirect:/user/dashboard";
			} 
			else {
				System.out.println("❌ PASSWORD MISMATCH!");
				model.addAttribute("error2", "❌ Invalid email or password");
				return "Login";
			}
		} catch (Exception e) {
			e.printStackTrace();
			model.addAttribute("error2", "❌ Login failed: " + e.getMessage());
			return "Login";
		}
	}
	
	// ========== USER REGISTRATION ==========
	@PostMapping("/saveUser")
	public String saveUser(@RequestParam("name") String name,
						  @RequestParam("email") String email,
						  @RequestParam("password") String password,
						  RedirectAttributes redirectAttributes) {
		try {
			System.out.println("========== REGISTER DEBUG ==========");
			System.out.println("Name: " + name);
			System.out.println("Email: " + email);
			System.out.println("Password: " + password);
			
			User existingUser = userServices.getUserByEmail(email);
			if(existingUser != null) {
				System.out.println("❌ Email already exists!");
				redirectAttributes.addFlashAttribute("error", "❌ Email already registered! Please use a different email.");
				return "redirect:/register";
			}
			
			User user = new User();
			user.setUname(name);
			user.setUemail(email);
			user.setUpassword(password);
			
			userServices.addUser(user);
			System.out.println("✅ User registered successfully!");
			
			redirectAttributes.addFlashAttribute("success", "✅ Registration successful! Please login with your credentials.");
			
			return "redirect:/login";
			
		} catch (Exception e) {
			e.printStackTrace();
			redirectAttributes.addFlashAttribute("error", "❌ Registration failed: " + e.getMessage());
			return "redirect:/register";
		}
	}
	
	// ========== LOGOUT ==========
	@GetMapping("/logout")
	public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
		session.invalidate();
		redirectAttributes.addFlashAttribute("info", "You have been logged out successfully.");
		return "redirect:/login";
	}

	// ========== SEARCH PRODUCT ==========
	@PostMapping("/product/search")
	public String searchHandler(@RequestParam("productName") String name, 
							   Model model,
							   HttpSession session) {
		
		User loggedInUser = (User) session.getAttribute("loggedInUser");
		if(loggedInUser == null) {
			return "redirect:/login";
		}
		
		Product product = this.productServices.getProductByName(name);
		
		if(product == null) {
			model.addAttribute("message", "SORRY...! Product Unavailable");
			List<Orders> orders = this.orderServices.getOrdersForUser(loggedInUser);
			model.addAttribute("orders", orders);
			model.addAttribute("name", loggedInUser.getUname());
			return "BuyProduct";
		}
		
		List<Orders> orders = this.orderServices.getOrdersForUser(loggedInUser);
		model.addAttribute("orders", orders);
		model.addAttribute("product", product);
		model.addAttribute("name", loggedInUser.getUname());
		return "BuyProduct";
	}

	// ========== 🔥 FIXED ADMIN DASHBOARD - WITH TRANSACTIONS ==========
	@GetMapping("/admin/services")
	public String adminDashboard(Model model, HttpSession session) {
		
		// Database se saare records fetch karo
		List<User> users = this.userServices.getAllUser();
		List<Admin> admins = this.adminServices.getAll(); 
		List<Product> products = this.productServices.getAllProducts();
		List<Orders> orders = this.orderServices.getOrders();
		
		// 🔥🔥🔥 GET ALL PAYMENT TRANSACTIONS
		List<PaymentTransaction> transactions = paymentRepository.findAllByOrderByCreatedAtDesc();
		
		// Latest products fetch karo
		List<Product> latestProducts = this.productServices.getLatestProducts();
		boolean hasNewProducts = latestProducts != null && !latestProducts.isEmpty();
		Product newestProduct = hasNewProducts ? latestProducts.get(0) : null;
		
		// Model mein saari lists add karo
		model.addAttribute("users", users);
		model.addAttribute("admins", admins);
		model.addAttribute("products", products);
		model.addAttribute("orders", orders);
		model.addAttribute("transactions", transactions);  // 🔥 ADDED
		model.addAttribute("hasNewProducts", hasNewProducts);
		model.addAttribute("newestProduct", newestProduct);
		
		// Success message from flash attributes
		if(session.getAttribute("success") != null) {
			model.addAttribute("success", session.getAttribute("success"));
			session.removeAttribute("success");
		}

		return "Admin_Page";
	}

	// ========== ADMIN MANAGEMENT ==========
	@GetMapping("/addAdmin")
	public String addAdminPage() {
		return "Add_Admin";
	}

	@PostMapping("/addingAdmin")
	public String addAdmin(@ModelAttribute Admin admin, RedirectAttributes redirectAttributes) {
		this.adminServices.addAdmin(admin);
		redirectAttributes.addFlashAttribute("success", "✅ Admin added successfully!");
		return "redirect:/admin/services";
	}

	@PostMapping("/updatingAdmin/{id}")
	public String updateAdmin(@ModelAttribute Admin admin, 
							@PathVariable("id") int id,
							RedirectAttributes redirectAttributes,
							Model model) {
		
		System.out.println("========== UPDATE ADMIN ==========");
		System.out.println("Admin ID: " + id);
		System.out.println("Admin Name: " + admin.getAdminName());
		System.out.println("Admin Email: " + admin.getAdminEmail());
		
		try {
			this.adminServices.updateAdmin(admin, id);
			redirectAttributes.addFlashAttribute("success", "✅ Admin updated successfully!");
			System.out.println("✅ Admin updated successfully!");
			return "redirect:/admin/services";
		} catch (Exception e) {
			e.printStackTrace();
			model.addAttribute("error", "❌ Error updating admin: " + e.getMessage());
			return "Update_Admin";
		}
	}

	@GetMapping("/updateAdmin/{adminId}")
	public String updateAdminPage(@PathVariable("adminId") int id, 
								Model model) {
		Admin admin = this.adminServices.getAdmin(id);
		model.addAttribute("admin", admin);
		return "Update_Admin";
	}

	@GetMapping("/deleteAdmin/{id}")
	public String deleteAdmin(@PathVariable("id") int id, RedirectAttributes redirectAttributes) {
		this.adminServices.deleteAdmin(id);
		redirectAttributes.addFlashAttribute("success", "✅ Admin deleted successfully!");
		return "redirect:/admin/services";
	}

	// ========== PRODUCT MANAGEMENT ==========
	@GetMapping("/addProduct")
	public String addProductPage() {
		return "Add_Product";
	}

	@PostMapping("/addingProduct")
	public String addProduct(
			@ModelAttribute Product product,
			@RequestParam("productImage") MultipartFile file,
			@RequestParam(value = "category", required = false, defaultValue = "Green Tea") String category,
			RedirectAttributes redirectAttributes,
			Model model) {
		try {
			product.setCategory(category);
			product.setInStock(true);
			product.setOrganic(true);
			
			Product savedProduct = this.productServices.addProduct(product, file);
			redirectAttributes.addFlashAttribute("success", "✅ Product added successfully!");
		} catch (IOException e) {
			redirectAttributes.addFlashAttribute("error", "❌ Error uploading image: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "❌ Error adding product: " + e.getMessage());
			e.printStackTrace();
		}
		return "redirect:/admin/services";
	}

	@PostMapping("/updatingProduct/{id}")
	public String updateProduct(
			@ModelAttribute Product product,
			@PathVariable("id") int id,
			@RequestParam(value = "productImage", required = false) MultipartFile file,
			RedirectAttributes redirectAttributes,
			Model model) {
		try {
			this.productServices.updateProduct(product, id, file);
			redirectAttributes.addFlashAttribute("success", "✅ Product updated successfully!");
			return "redirect:/admin/services";
		} catch (IOException e) {
			model.addAttribute("error", "❌ Error updating image: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			model.addAttribute("error", "❌ Error updating product: " + e.getMessage());
			e.printStackTrace();
		}
		return "Update_Product";
	}

	@GetMapping("/updateProduct/{productId}")
	public String updateProductPage(@PathVariable("productId") int id, 
								  Model model) {
		Product product = this.productServices.getProduct(id);
		model.addAttribute("product", product);
		return "Update_Product";
	}

	@GetMapping("/deleteProduct/{id}")
	public String deleteProduct(@PathVariable("id") int id, RedirectAttributes redirectAttributes) {
		try {
			this.productServices.deleteProduct(id);
			redirectAttributes.addFlashAttribute("success", "✅ Product deleted successfully!");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "❌ Error deleting product: " + e.getMessage());
			e.printStackTrace();
		}
		return "redirect:/admin/services";
	}

	// ========== USER MANAGEMENT ==========
	@GetMapping("/addUser")
	public String addUserPage() {
		return "Add_User";
	}

	@PostMapping("/addingUser")
	public String addUser(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
		try {
			user.setUpassword("2330");
			this.userServices.addUser(user);
			redirectAttributes.addFlashAttribute("success", "✅ User added successfully!");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "❌ Error adding user: " + e.getMessage());
		}
		return "redirect:/admin/services";
	}

	@PostMapping("/updatingUser/{id}")
	public String updateUser(@ModelAttribute User user, 
							@PathVariable("id") Long id, 
							RedirectAttributes redirectAttributes,
							Model model) {
		try {
			user.setOrders(null);
			user.setUId(id);
			this.userServices.updateUser(user, id);
			redirectAttributes.addFlashAttribute("success", "✅ User updated successfully!");
			return "redirect:/admin/services";
		} catch (Exception e) {
			e.printStackTrace();
			model.addAttribute("error", "❌ Error updating user: " + e.getMessage());
			return "Update_User";
		}
	}

	@GetMapping("/updateUser/{userId}")
	public String updateUserPage(@PathVariable("userId") Long userId, 
							   Model model) {
		User user = this.userServices.getUser(userId);
		model.addAttribute("user", user);
		return "Update_User";
	}

	@GetMapping("/deleteUser/{id}")
	public String deleteUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		try {
			this.userServices.deleteUser(id);
			redirectAttributes.addFlashAttribute("success", "✅ User deleted successfully!");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "❌ Error deleting user: " + e.getMessage());
		}
		return "redirect:/admin/services";
	}

	// ========== ORDER MANAGEMENT ==========
	@PostMapping("/product/order")
	public String orderHandler(@ModelAttribute Orders order, 
							  Model model,
							  HttpSession session,
							  RedirectAttributes redirectAttributes) {
		
		User loggedInUser = (User) session.getAttribute("loggedInUser");
		if(loggedInUser == null) {
			redirectAttributes.addFlashAttribute("error", "❌ Please login first");
			return "redirect:/login";
		}
		
		double totalAmount = Logic.countTotal(order.getoPrice(), order.getoQuantity());
		order.setTotalAmmout(totalAmount);
		order.setUser(loggedInUser);
		order.setOrderDate(new Date());
		order.setStatus("Pending");
		
		this.orderServices.saveOrder(order);
		model.addAttribute("amount", totalAmount);
		
		return "Order_success";
	}

	@GetMapping("/product/back")
	public String back(Model model, HttpSession session) {
		
		User loggedInUser = (User) session.getAttribute("loggedInUser");
		if(loggedInUser == null) {
			return "redirect:/login";
		}
		
		List<Orders> orders = this.orderServices.getOrdersForUser(loggedInUser);
		model.addAttribute("orders", orders);
		model.addAttribute("name", loggedInUser.getUname());
		
		return "BuyProduct";
	}
}