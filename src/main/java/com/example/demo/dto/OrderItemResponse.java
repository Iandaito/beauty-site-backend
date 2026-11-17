package com.example.demo.dto;

public record OrderItemResponse(
		Integer productId,
		String productName,
		Long unitPrice,
		Integer quantity,
		Long subtotal) {
	
}
