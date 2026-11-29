package com.example.demo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.StripeWebhookService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;

@RestController
@RequestMapping("/api/stripe")
public class StripeWebhookController {

	private static final Logger log = LoggerFactory.getLogger(StripeWebhookController.class);

	@Value("${stripe.webhook-secret}")
	private String webhookSecret;

	private final StripeWebhookService stripeWebhookService;

	public StripeWebhookController(StripeWebhookService stripeWebhookService) {
		this.stripeWebhookService = stripeWebhookService;
	}

	@PostMapping("/webhook")
	public ResponseEntity<String> webhook(
			@RequestBody String payload,
			@RequestHeader("Stripe-Signature") String signature) {

		Event event;
		try {
			event = Webhook.constructEvent(payload, signature, webhookSecret);
		} catch (SignatureVerificationException e) {
			return ResponseEntity.badRequest().body("Invalid signature");
		}

		try {
			stripeWebhookService.handle(event);
		} catch (StripeException e) {
			log.error("Webhook の処理に失敗しました：{}", event.getId(), e);
			return ResponseEntity.internalServerError().body("failed");   
		}

		return ResponseEntity.ok("ok");
	}
}