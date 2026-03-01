package com.business;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

// @ControllerAdvice annotation batata hai ki yeh class global exception handler hai
// Iska matlab yeh controller saare controllers ke exceptions handle karega
// Agar kisi bhi controller mein exception aata hai to yeh class usse handle karegi
@ControllerAdvice
public class Exceptions
{

	// @ResponseStatus annotation batata hai ki HTTP response ka status code kya hoga
	// value = HttpStatus.INTERNAL_SERVER_ERROR means HTTP 500 error
	// Internal Server Error - server-side kuch galat hua
	@ResponseStatus(value=HttpStatus.INTERNAL_SERVER_ERROR)

	// @ExceptionHandler annotation batata hai ki yeh method kis type ke exceptions ko handle karega
	// value = Exception.class means saare exceptions (Exception class ke subtypes)
	// Yeh method kisi bhi exception ko handle kar lega
	@ExceptionHandler(value=Exception.class) 
	public String handler()
	{
		// Console mein message print karo debugging ke liye
		System.out.println("Exception Handled....!!!!");
		
		// "exception" naam ka view return karo
		// Iska matlab exception.html page show hoga user ko
		return "exception"; 
	}
}