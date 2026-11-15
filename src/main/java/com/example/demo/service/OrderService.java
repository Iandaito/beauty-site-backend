package com.example.demo.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.OrderItem;
import com.example.demo.entity.Product;
import com.example.demo.entity.PurchaseOrder;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.PurchaseOrderRepository;

@Service
public class OrderService {
	
	private final PurchaseOrderRepository orderRepository;
	private final ProductRepository productRepository;
	
	public OrderService(
			PurchaseOrderRepository orderRepository,
			ProductRepository productRepository) {
		this.orderRepository=orderRepository;
		this.productRepository=productRepository;
	}
	
	@Transactional
	public void completeOrder(
			String paymentIntentId) {
		PurchaseOrder order = 
				orderRepository
					.findByStripePaymentIntentId(
							paymentIntentId
							)
					.orElseThrow();
		
		if("PAID".equals(order.getStatus())) {
			return;
	}
	
		for(OrderItem item :order.getItems()) {
			Product product =
				productRepository
					.findById(item.getProductId())
					.orElseThrow();
			
			if(product.getStock()<item.getQuantity()) {
				throw new IllegalStateException("在庫が不足しています");
			}
			
			product.setStock(
					product.getStock()
					- item.getQuantity()
					);
			
			productRepository.save(product);
		}
		
		order.setStatus("PAID");
		order.setPaidAt(LocalDateTime.now());
		
		orderRepository.save(order);	
	
	}
}
