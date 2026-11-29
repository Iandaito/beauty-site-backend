package com.example.demo.controller;

import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.PaymentRequest;
import com.example.demo.service.CheckoutService;
import com.example.demo.service.OutOfStockException;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

	private final CheckoutService checkoutService;

	public PaymentController(CheckoutService checkoutService) {
		this.checkoutService = checkoutService;
	}

	@PostMapping("/create")
	public Map<String, String> createPayment(
			@Valid @RequestBody PaymentRequest request,
			@CookieValue(value = "guestId", required = false) String guestId) {

		String clientSecret = checkoutService.createPayment(request, guestId);
		return Map.of("clientSecret", clientSecret);
	}

	@ExceptionHandler(OutOfStockException.class)
	public ResponseEntity<Map<String, String>> handleOutOfStock(OutOfStockException e) {
		return ResponseEntity
				.status(HttpStatus.CONFLICT)
				.body(Map.of("message", e.getMessage()));
	}
}