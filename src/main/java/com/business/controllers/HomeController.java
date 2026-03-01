package com.business.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.business.entities.Product;
import com.business.entities.User;
import com.business.loginCredentials.AdminLogin;
import com.business.repositories.UserRepository;
import com.business.services.ProductServices;

@Controller
public class HomeController {

    @Autowired
    private ProductServices productServices;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public String root() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String home() {
        return "Home";
    }

    @GetMapping("/products")
    public String products(Model model) {
        List<Product> allProducts = this.productServices.getAllProducts();
        model.addAttribute("products", allProducts);
        return "Products";
    }

    @GetMapping("/location")
    public String location() {
        return "Locate_us";
    }

    @GetMapping("/about")
    public String about() {
        return "About";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("adminLogin", new AdminLogin());
        return "Login";
    }

    @GetMapping("/register")
    public String register() {
        return "Register";
    }

    // ========== 🚨🚨🚨 COMMENT OUT KARO YE POORA METHOD ==========
    /*
    @PostMapping("/saveUser")
    public String saveUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password) {

        User existingUser = userRepository.findByUemail(email);
        
        if (existingUser != null) {
            System.out.println("Email already exists!");
            return "redirect:/register?error=email_exists";
        }

        User user = new User();
        user.setUname(name);
        user.setUemail(email);
        user.setUpassword(password);

        userRepository.save(user);
        System.out.println("User Saved Successfully!");

        return "redirect:/login?success=registered";
    }
    */
}