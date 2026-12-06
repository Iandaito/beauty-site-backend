package com.example.demo.service;


import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.demo.service.PaymentCompletionService;
import com.example.demo.entity.PurchaseOrder;
import com.example.demo.repository.PurchaseOrderRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;

@Component
public class OrderExpirationScheduler {

	private static final long RESERVATION_MINUTES = 10;
	
	private final PurchaseOrderRepository orderRepository;
	private final OrderService  orderService;
	private final PaymentCompletionService paymentCompletionService;
	private static final Logger log = LoggerFactory.getLogger(OrderExpirationScheduler.class);
	
	public OrderExpirationScheduler(PurchaseOrderRepository orderRepository,
			OrderService orderService,
			PaymentCompletionService paymentCompletionService) {
		this.orderRepository = orderRepository;
		this.orderService =orderService;
		this.paymentCompletionService = paymentCompletionService;
		}
	
	
@Scheduled(fixedDelay = 60_000)
public void expireUnpaidOrders() {
	LocalDateTime cutoff = LocalDateTime.now().minusMinutes(RESERVATION_MINUTES);
	
	for(PurchaseOrder order : orderRepository.findByStatusAndCreatedAtBefore("PENDING",cutoff)) {
		
		try {
			String paymentIntentId = order.getStripePaymentIntentId();
			
			if (paymentIntentId != null) {
				PaymentIntent intent = PaymentIntent.retrieve(paymentIntentId);
				String status = intent.getStatus();
				if("succeeded".equals(status)){
					log.warn("Webhook が届いていない支払い済みの注文を確定します：注文{}",order.getId());
					paymentCompletionService.complete(paymentIntentId);
					continue;
					}
				if("processing".equals(status)) {
					continue;
				}
				if(!"canceled".equals(status)) {
				intent.cancel();
				}
			}
			
			orderService.cancelPendingOrder(order.getId(),"EXPIRED");
			
			
		}catch(StripeException | RuntimeException e) {
			log.error("期限切れ処理に失敗：注文{}",order.getId(),e);
		}
	  }
	}
}
