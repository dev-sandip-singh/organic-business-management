// package com.business.controllers;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Controller;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.ModelAttribute;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestMapping;

// import com.business.entities.Product;
// import com.business.services.ProductServices;

// @Controller
// @RequestMapping("/product") // 👈 ADD THIS - Sab URLs ab /product se start honge
// public class ProductController 
// {
// 	@Autowired
// 	private ProductServices productServices;

// 	//	AddProduct - URL changed to /product/addingProduct
// 	@PostMapping("/addingProduct")
// 	public String addProduct(@ModelAttribute Product product)
// 	{
// 		this.productServices.addProduct(product);
// 		return "redirect:/admin/services";
// 	}

// 	//	UpdateProduct - URL changed to /product/updatingProduct/{productId}
// 	@GetMapping("/updatingProduct/{productId}")
// 	public String updateProduct(@ModelAttribute Product product,
// 	                            @PathVariable("productId") int id)
// 	{
// 		this.productServices.updateproduct(product, id);
// 		return "redirect:/admin/services";
// 	}

// 	//	DeleteProduct - URL changed to /product/deleteProduct/{productId}
// 	@GetMapping("/deleteProduct/{productId}")
// 	public String delete(@PathVariable("productId") int id)
// 	{
// 		this.productServices.deleteProduct(id);
// 		return "redirect:/admin/services";
// 	}
// }