package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record ProductUpdataRequest(
		@NotBlank @Size(max=100) String name,
		@NotNull @Min(1) @Max(9_999_999) Long price,
		@NotNull @Min(0) @Max(100_000)  Integer stock) {

}
