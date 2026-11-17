package com.example.demo.dto;

import java.util.List;

public record PaymentRequest (
		String email,
		List<CartItemRequest>items){

}
