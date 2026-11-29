package com.example.demo.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.PurchaseOrder;


public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder,Long>{

	@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT o FROM PurchaseOrder o WHERE o.id  = :id")
	Optional<PurchaseOrder>
		findByIdForUpdate(@Param("id")Long id);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT o FROM PurchaseOrder o WHERE o.stripePaymentIntentId = :paymentIntentId")
	Optional<PurchaseOrder>
		findByStripePaymentIntentIdForUpdate(@Param("paymentIntentId") String id);
	
	Optional<PurchaseOrder>
	findByStripePaymentIntentId(
			String stripePaymentId);
	
	Optional<PurchaseOrder>
	findByOrderToken(
			String orderToken
			);
	
	List<PurchaseOrder>
	findByStatusAndCreatedAtBefore(String status, LocalDateTime createdAt);
}
