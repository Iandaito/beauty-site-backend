package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.EmailService;
import com.example.demo.service.OrderService;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.net.Webhook;

@RestController
@RequestMapping("/api/stripe")
public class StripeWebhookController {

	@Value("${stripe.webhook-secret}")
	private String webhookSecret;
	
	private final OrderService orderService;
	
	private final EmailService emailService;
	
	public StripeWebhookController(
			OrderService orderService,
			EmailService emailService) {
		this.orderService=orderService;
		this.emailService=emailService;
	}
	
	@PostMapping("/webhook")
	public ResponseEntity<String> webhook(
			@RequestBody String payload,
			@RequestHeader("Stripe-Signature")
			String signature){
		
		
		System.out.println("=== Webhook到着 ===");
		
		Event event;
		
		try {
			event =Webhook.constructEvent(
					payload,
					signature,
					webhookSecret
					);
					
		}catch(SignatureVerificationException e) {
			return ResponseEntity
					.badRequest()
					.body("Invalid signature");
		}
		
		System.out.println(
				"Webhookイベント"+ event.getType());
		
		System.out.println(
			    "Webhook API Version：" + event.getApiVersion()
			);

			System.out.println(
			    "stripe-java API Version：" + Stripe.API_VERSION
			);
		
		if ("payment_intent.succeeded".equals(event.getType())) {
			
			System.out.println("===決済成功===");
			
		    var deserializer =
		            event.getDataObjectDeserializer();

		    var optionalObject =
		            deserializer.getObject();

		    System.out.println(
		            "StripeObject存在：" + optionalObject.isPresent()
		        );
		    
		    if (optionalObject.isEmpty()) {

		        System.out.println(
		            "PaymentIntentの変換に失敗しました"
		        );

		        return ResponseEntity
		            .internalServerError()
		            .body("Webhookデータの変換に失敗");
		    }

		    StripeObject object =
		        optionalObject.get();

		    System.out.println(
		        "StripeObject：" + object.getClass().getName()
		    );

			

			
			if(object instanceof PaymentIntent paymentIntent) {
				
		        System.out.println(
		                "PaymentIntent取得成功：" +
		                paymentIntent.getId()
		            );
				
				orderService.completeOrder(
						paymentIntent.getId()
						);
				
				emailService.sendOrderConfirmation(
						paymentIntent.getId()
						);
				
		        System.out.println(
		                "completeOrder終了"
		            );
			}
		}
		
		return ResponseEntity.ok("ok");
		
	}
	
	
	
	
}
