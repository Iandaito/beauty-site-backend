package com.example.demo.service;


import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.CartItemRequest;
import com.example.demo.dto.PaymentRequest;
import com.example.demo.entity.OrderItem;
import com.example.demo.entity.Product;
import com.example.demo.entity.PurchaseOrder;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.PurchaseOrderRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;

@Service
public class CheckoutService {

	private final ProductRepository productRepository;
	private final PurchaseOrderRepository orderRepository;
	private final OrderService orderService;

	public CheckoutService(
			ProductRepository productRepository,
			PurchaseOrderRepository orderRepository,
			OrderService orderService) {
		this.productRepository = productRepository;
		this.orderRepository = orderRepository;
		this.orderService = orderService;
	}


	public String createPayment(PaymentRequest request, String guestId) {

		
		
		PurchaseOrder order = buildOrder(request, guestId);

	
		order = orderService.reserveStockAndSave(order);

		try {
			PaymentIntentCreateParams params =
				PaymentIntentCreateParams.builder()
					.setAmount(order.getTotalAmount())
					.setCurrency("jpy")
					.build();

			PaymentIntent paymentIntent = PaymentIntent.create(params);

			order.setStripePaymentIntentId(paymentIntent.getId());
			orderRepository.save(order);

			return paymentIntent.getClientSecret();

		} catch (StripeException e) {
		
			orderService.cancelPendingOrder(order.getId(), "FAILED");
			throw new ResponseStatusException(
					HttpStatus.BAD_GATEWAY, "決済情報の作成に失敗しました", e);
		}
	}


	private PurchaseOrder buildOrder(PaymentRequest request, String guestId) {

		

		long total = 0L;
		PurchaseOrder order = new PurchaseOrder(
				0L, request.name(), request.email(), request.address(),
				request.phonenumber(), guestId);

		Map<Integer,Integer>quantities =new HashMap<>();
		for (CartItemRequest item : request.items()) {


			
			int totalQuantity = quantities.merge(item.id(),item.quantity(),Integer::sum);
			if(totalQuantity >10) {
				throw badRequest("同じ商品は10個までです");
			}
			
			Product product = productRepository.findById(item.id())
					.orElseThrow(() -> badRequest("商品が存在しません"));

			if (product.getPrice() == null || product.getStock() == null) {
				throw badRequest("商品情報が不正です");
			}

			long subtotal = product.getPrice() * item.quantity();
			total += subtotal;

			order.addItem(new OrderItem(
					product.getId(), product.getName(),
					product.getPrice(), item.quantity(), subtotal));
		}

		if (total <= 0 || total > 99_999_999L) {
			throw badRequest("決済金額が不正です");
		}
 
		order.setTotalAmount(total);
		return order;
	}

	private ResponseStatusException badRequest(String message) {
		return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
	}
}