package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.OrderItemResponse;
import com.example.demo.dto.OrderResponse;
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
	
	@Transactional(readOnly = true)
	public OrderResponse getOrderByToken(String token) {
		
		
		PurchaseOrder order = orderRepository
				.findByOrderToken(token)
				.orElseThrow(()->
						new ResponseStatusException(
								HttpStatus.NOT_FOUND,
								"注文が見つかりません")
						);
		return convertToResponse(order);
	}
	
	
	
	
	@Transactional(readOnly = true)
    public List<OrderResponse> getOrders() {

        List<PurchaseOrder> orders =
            orderRepository.findAll(
                Sort.by(
                    Sort.Direction.DESC,
                    "id"
                )
            );

        return orders.stream()
            .map(this::convertToResponse)
            .toList();
    }

	
	private OrderResponse convertToResponse(
			PurchaseOrder order) {
	      

	            List<OrderItemResponse> items =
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
					.orElseThrow(()->
							new IllegalStateException("商品が見つかりません")
							);
			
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
