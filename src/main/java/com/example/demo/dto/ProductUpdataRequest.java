package com.example.demo.dto;

public record ProductUpdataRequest(
		String name,
		Long price,
		Integer stock) {

}
