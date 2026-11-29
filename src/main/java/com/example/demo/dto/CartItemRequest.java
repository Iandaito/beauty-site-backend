package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartItemRequest(
		@NotNull Integer id,
		@NotNull @Min(1) @Max(100) Integer quantity) {
}
