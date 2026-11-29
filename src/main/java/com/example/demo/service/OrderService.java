package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.OrderItemResponse;
import com.example.demo.dto.OrderResponse;
import com.example.demo.entity.OrderItem;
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
	public boolean completeOrder(
			String paymentIntentId) {
		PurchaseOrder order = 
				orderRepository
					.findByStripePaymentIntentIdForUpdate(
							paymentIntentId
							)
					.orElseThrow(()-> new IllegalStateException("注文が見つかりませんでした。")); 
		
		if("PAID".equals(order.getStatus())) {
			return true;
		}
		if("OUT_OF_STOCK".equals(order.getStatus()) || "REFUNDED".equals(order.getStatus())) {
			return false;
		}
	
		
		if(!Boolean.TRUE.equals(order.getStockReserved())) {
			if(!tryReserve(order)) {
				order.setStatus("OUT_OF_STOCK");
				return false;
			}
			order.setStockReserved(true);
		}
	

		order.setStatus("PAID");
		order.setPaidAt(LocalDateTime.now());
		
		return true;
	
	}
	
	
	private boolean tryReserve(PurchaseOrder order) {
		List<OrderItem> items = new ArrayList<>(order.getItems());
		items.sort(Comparator.comparing(OrderItem::getProductId));
		
		
		List<OrderItem> reserved = new ArrayList<>();
		for(OrderItem item : items) {
			if(productRepository.decreaseStockIfAvailable(item.getProductId(),
					item.getQuantity()) ==0){
				for(OrderItem reservedItem : reserved) {
					productRepository.increaseStock(reservedItem.getProductId(),reservedItem.getQuantity());
				}
				return false;
				}
				reserved.add(item);
				}
		return true;
	}
	
	
	
	
@Transactional
public PurchaseOrder reserveStockAndSave(PurchaseOrder order) {
	
	List<OrderItem> items = new ArrayList<>(order.getItems());
	items.sort(Comparator.comparing(OrderItem::getProductId));
	
	for(OrderItem item : items) {
		int updated = productRepository.decreaseStockIfAvailable(
				item.getProductId(),item.getQuantity());
		
		if(updated == 0) {
			throw new OutOfStockException(item.getProductName());
		}

	}
	
	order.setStockReserved(true);
	return orderRepository.save(order);
	
}

@Transactional
public void cancelPendingOrder(Long orderId, String newStatus) {
	PurchaseOrder order =orderRepository.findByIdForUpdate(orderId).orElseThrow();
	releaseIfPending(order,newStatus);
}

@Transactional
public void cancelPendingOrderByPaymentIntent(String paymentIntentId, String newStatus) {
	orderRepository.findByStripePaymentIntentIdForUpdate(paymentIntentId)
		.ifPresent(order -> releaseIfPending(order,newStatus));
	}

@Transactional
public void markRefunded(String paymentIntentId) {
	
	orderRepository.findByStripePaymentIntentIdForUpdate(paymentIntentId)
		.ifPresent(order ->{
			if("OUT_OF_STOCK".equals(order.getStatus())) {
				order.setStatus("REFUNDED");
			}
		});
	
	
	
}



private void releaseIfPending(PurchaseOrder order, String newStatus) {
	if(!"PENDING".equals(order.getStatus())) {
		return ;
	}
	if(Boolean.TRUE.equals(order.getStockReserved())) {
		for(OrderItem item : order.getItems()) {
			productRepository.increaseStock(item.getProductId(),item.getQuantity());
		}
		order.setStockReserved(false);
	 }
	order.setStatus(newStatus);
	}

}
