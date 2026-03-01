// package com.business.controllers;

// import jakarta.servlet.RequestDispatcher;
// import jakarta.servlet.http.HttpServletRequest;
// import org.springframework.boot.web.servlet.error.ErrorController;
// import org.springframework.http.HttpStatus;
// import org.springframework.stereotype.Controller;
// import org.springframework.ui.Model;
// import org.springframework.web.bind.annotation.RequestMapping;

// @Controller
// public class CustomErrorController implements ErrorController {

//     @RequestMapping("/error")
//     public String handleError(HttpServletRequest request, Model model) {
        
//         // Get error status
//         Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
//         Object path = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        
//         int statusCode = 404;
//         if (status != null) {
//             statusCode = Integer.parseInt(status.toString());
//         }
        
//         // Log the error
//         System.out.println("❌ Error " + statusCode + " occurred at: " + path);
        
//         // Add attributes to model
//         model.addAttribute("status", statusCode);
//         model.addAttribute("path", path);
//         model.addAttribute("timestamp", new java.util.Date());
        
//         // Return appropriate error page based on status
//         if (statusCode == 404) {
//             return "error"; // Our custom 404 page
//         } else if (statusCode == 500) {
//             return "error"; // Same page for now
//         } else {
//             return "error";
//         }
//     }

//     public String getErrorPath() {
//         return "/error";
//     }
// }