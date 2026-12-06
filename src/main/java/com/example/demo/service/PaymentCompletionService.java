package com.example.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.stripe.exception.StripeException;
import com.stripe.model.Refund;
import com.stripe.net.RequestOptions;
import com.stripe.param.RefundCreateParams;

@Service
public class PaymentCompletionService {

	private static final Logger log = 
			LoggerFactory.getLogger(PaymentCompletionService.class);
			
	private final OrderService orderService;
	private final EmailService emailService;
	
	public PaymentCompletionService(OrderService  orderService, EmailService emailService) {
		this.orderService =orderService;
		this.emailService=emailService;
	}
	
	public void complete(String paymentIntentId)
		throws StripeException{
		if(orderService.completeOrder(paymentIntentId)) {
			emailService.sendOrderConfirmation(paymentIntentId);
			return;
		}
		log.warn("在庫を確保できなかった為返金いたします：{}",paymentIntentId);
		
		
		Refund.create(
				RefundCreateParams.builder()
					.setPaymentIntent(paymentIntentId)
					.build(),
				RequestOptions.builder()
					.setIdempotencyKey("refund-"+paymentIntentId)
					.build());
				
		
		orderService.markRefunded(paymentIntentId);
	}
	
	
}
