package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.PurchaseOrder;



public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder,Long>{

	Optional<PurchaseOrder>
		findByStripePaymentIntentId(
				String stripePaymentId);
	
	Optional<PurchaseOrder>
		findByOrderToken(
				String orderToken
				);
}
