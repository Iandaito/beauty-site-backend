package com.example.demo.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record PaymentRequest(
		@NotBlank(message = "メールアドレスが無効です") @Email String email,
		@NotBlank(message = "住所が無効です") String address,
		@NotBlank(message = "氏名が無効です") String name,
		@NotBlank(message = "電話番号が無効です") String phonenumber,
		@NotEmpty @Size(max = 50) List<@Valid CartItemRequest> items) {
}
