package com.example.demo.dto;

import java.util.List;

public record PaymentRequest (
		String email,
		String address,
		String name,
		String phonenumber,
		List<CartItemRequest>items){

}
