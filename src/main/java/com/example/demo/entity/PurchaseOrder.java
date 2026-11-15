package com.example.demo.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;


@Entity
@Table(name="orders")
public class PurchaseOrder {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	private Long totalAmount;
	
	private String status;
	
	private String stripePaymentIntentId;
	
	private LocalDateTime createdAt;
	
	private LocalDateTime paidAt;
	
	@OneToMany(
			mappedBy = "order",
			cascade = CascadeType.ALL,
			orphanRemoval = true
	)
	private List<OrderItem>items = new ArrayList<>();
	
	public PurchaseOrder() {
	}
	
	public PurchaseOrder(Long totalAmount) {
	
	this.totalAmount = totalAmount;
	this.status = "PENDING";
	this.createdAt =LocalDateTime.now();
	}

	public void addItem(OrderItem item) {
		items.add(item);
		item.setOrder(this);
	}
	
	public Long getId() {
		return id;
	}
	
	public Long getTotalAmount() {
		return totalAmount;
	}
	
	public String getStatus() {
		return status;
	}
	
	public String getStripePaymentIntentId() {
		return stripePaymentIntentId;
	}
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	
	public LocalDateTime getPaiddAt() {
		return paidAt;
	}
	
	public List<OrderItem>getItems(){
		return items;
	}
	
	public void setStatus(String status) {
		this.status=status;
	}
	
	public void setStripePaymentIntentId(String stripePaymentIntentId) {
		this.stripePaymentIntentId=stripePaymentIntentId;
	}
	
	public void setPaidAt(LocalDateTime paidAt) {
		this.paidAt = paidAt;
				
	}
}
