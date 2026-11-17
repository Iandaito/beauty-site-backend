package com.example.demo.dto;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
		Long id,
		Long totalAmount,
		String status,
		LocalDateTime createdAt,
		LocalDateTime paidAt,
		List<OrderItemResponse>items
		) {

}
