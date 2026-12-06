package com.example.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;

import com.example.demo.service.PaymentCompletionService;

@Service
public class StripeWebhookService {

	private static final Logger log = LoggerFactory.getLogger(StripeWebhookService.class);

	private final OrderService orderService;
	private final PaymentCompletionService paymentCompletionService;

	public StripeWebhookService(OrderService orderService, PaymentCompletionService paymentCompletionService) {
		this.orderService = orderService;
		this.paymentCompletionService = paymentCompletionService;
	}


	public void handle(Event event) throws StripeException {

		log.info("Webhook を受信：{}（{}）", event.getType(), event.getId());

		switch (event.getType()) {
			case "payment_intent.succeeded" ->
				paymentCompletionService.complete(toPaymentIntent(event).getId());

			case "payment_intent.canceled" ->
				orderService.cancelPendingOrderByPaymentIntent(
						toPaymentIntent(event).getId(), "CANCELED");

			default ->
				log.debug("処理しないイベント：{}", event.getType());
		}
	}



	private PaymentIntent toPaymentIntent(Event event) {

		StripeObject object = event.getDataObjectDeserializer()
				.getObject()
				.orElseThrow(() -> new IllegalStateException(
						"Webhook のデータを変換できません（API バージョンが違う可能性があります）"));

		if (object instanceof PaymentIntent paymentIntent) {
			return paymentIntent;
		}
		throw new IllegalStateException("PaymentIntent ではありません：" + object.getClass().getName());
	}
}