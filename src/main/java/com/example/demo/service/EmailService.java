package com.example.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.OrderItem;
import com.example.demo.entity.PurchaseOrder;
import com.example.demo.repository.PurchaseOrderRepository;

@Service
public class EmailService {
	
	private final JavaMailSender mailSender;
	
	private final PurchaseOrderRepository orderRepository;
	
	@Value("${spring.mail.username}")
	private String fromAddress;
	
	public EmailService(
			JavaMailSender mailSender,
			PurchaseOrderRepository orderRepository) {
		
		this.mailSender = mailSender;
		this.orderRepository = orderRepository;
		
	}
	
	@Transactional
	public void sendOrderConfirmation(
			String paymentIntentId) {
		
		PurchaseOrder order =
				orderRepository
					.findByStripePaymentIntentId(
							paymentIntentId
					)
					.orElseThrow(()->
							new IllegalStateException(
									"注文が見つかりません"
									)
							);
		if(!"PAID".equals(order.getStatus())) {
			throw new IllegalStateException(
					"支払いが完了していません"
					);
		}
		
		if(Boolean.TRUE.equals(order.getEmailSent())) {
			return;
		}
		
		StringBuilder body =
				new StringBuilder();
		
		body.append("ご注文ありがとうございます　\n\n");
		
		body.append("注文番号：")
			.append(order.getId())
			.append("\n");
		
		body.append("注文日時：")
			.append(order.getCreatedAt())
			.append("\n\n");
		
		body.append("【注文内容】\n");
		
		for(OrderItem item : order.getItems()) {
			body.append(item.getProductName())
				.append("\n");
			
			body.append(
					String.format(
							"%,d円 x %,d個 = %,d円\n\n",
							item.getUnitPrice(),
							item.getQuantity(),
							item.getSubtotal()
							
							
							)
							
					);
		}
		
		body.append("-----------------------\n");
		
		body.append(
				String.format(
						"合計：%,d円\n",
						order.getTotalAmount()
						)
			);
		SimpleMailMessage message =
				new SimpleMailMessage();
		
		message.setFrom(fromAddress);
		
		message.setTo(order.getEmail());
		
		message.setSubject("【木花】ご注文ありがとうございます");
		
		message.setText(body.toString());
		
		mailSender.send(message);
		
		order.setEmailSent(true);
		
		orderRepository.save(order);
	}
	

}
