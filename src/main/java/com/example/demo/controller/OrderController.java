package com.example.demo.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.OrderItemResponse;
import com.example.demo.dto.OrderResponse;
import com.example.demo.entity.PurchaseOrder;
import com.example.demo.repository.PurchaseOrderRepository;

@RestController
@CrossOrigin(origins="http://localhost:5173")
@RequestMapping("/api/orders")
public class OrderController {

	private final PurchaseOrderRepository orderRepository;
	
	public OrderController(
			PurchaseOrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}
	
	@GetMapping
	public List<OrderResponse> getOrders(){
		
		List<PurchaseOrder> orders =
				orderRepository.findAll(
						Sort.by(
								Sort.Direction.DESC,
								"id")
						);
		return orders.stream()
				.map(order ->{
					
					List<OrderItemResponse>items =
							order.getItems()
							.stream()
							.map(item ->
									new OrderItemResponse(
											item.getProductId(),
											item.getProductName(),
											item.getUnitPrice(),
											item.getQuantity(),
											item.getSubtotal()
											)
									)
							.toList();
					
					return new OrderResponse(
							order.getId(),
							order.getTotalAmount(),
							order.getStatus(),
							order.getCreatedAt(),
							order.getPaidAt(),
							items
							);
				})
				.toList();
	}
	
}
