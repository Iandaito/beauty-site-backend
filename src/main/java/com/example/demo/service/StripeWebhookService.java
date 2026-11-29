package com.example.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.model.StripeObject;
import com.stripe.net.RequestOptions;
import com.stripe.param.RefundCreateParams;

@Service
public class StripeWebhookService {

	private static final Logger log = LoggerFactory.getLogger(StripeWebhookService.class);

	private final OrderService orderService;
	private final EmailService emailService;

	public StripeWebhookService(OrderService orderService, EmailService emailService) {
		this.orderService = orderService;
		this.emailService = emailService;
	}


	public void handle(Event event) throws StripeException {

		log.info("Webhook を受信：{}（{}）", event.getType(), event.getId());

		switch (event.getType()) {
			case "payment_intent.succeeded" ->
				handlePaymentSucceeded(toPaymentIntent(event));

			case "payment_intent.canceled" ->
				orderService.cancelPendingOrderByPaymentIntent(
						toPaymentIntent(event).getId(), "CANCELED");

			default ->
				log.debug("処理しないイベント：{}", event.getType());
		}
	}

	private void handlePaymentSucceeded(PaymentIntent paymentIntent) throws StripeException {

		String paymentIntentId = paymentIntent.getId();

		if (orderService.completeOrder(paymentIntentId)) {
			emailService.sendOrderConfirmation(paymentIntentId);
			return;
		}

		log.warn("在庫を確保できなかったため返金します：{}", paymentIntentId);

		Refund.create(
				RefundCreateParams.builder()
					.setPaymentIntent(paymentIntentId)
					.build(),
				RequestOptions.builder()
					.setIdempotencyKey("refund-" + paymentIntentId)
					.build());

		orderService.markRefunded(paymentIntentId);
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