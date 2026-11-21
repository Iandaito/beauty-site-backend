package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.OrderResponse;
import com.example.demo.service.OrderService;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

	private final OrderService orderService;
	
	public AdminOrderController(OrderService orderService) {
		this.orderService =orderService;
	}
	
	@GetMapping
	public List<OrderResponse> getOrders(){
		return orderService.getOrders();
	}
}
