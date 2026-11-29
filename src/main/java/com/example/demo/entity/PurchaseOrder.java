package com.example.demo.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
	
	private String email;
	
	private Boolean emailSent = false;
	
	private String address;
	
	private String customerName;
	
	private String orderToken;
	
	private String guestId;
	
	private String phonenumber;
	
	private Boolean stockReserved;

	@OneToMany(
			mappedBy = "order",
			cascade = CascadeType.ALL,
			orphanRemoval = true
	)
	private List<OrderItem>items = new ArrayList<>();
	
	public PurchaseOrder() {
	}
	
	public PurchaseOrder(
			Long totalAmount,
			String customerName,
			String email,
			String address,
			String phonenumber,
			String guestId) {
	this.totalAmount = totalAmount;
	this.customerName = customerName;
	this.email = email;
	this.emailSent = false;
	this.address = address;
	this.phonenumber = phonenumber;
	this.guestId =guestId;
	
	this.status = "PENDING";
	this.createdAt =LocalDateTime.now();
	this.orderToken =UUID.randomUUID().toString();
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
	
	public void setTotalAmount(long totalAmount) {
		this.totalAmount =totalAmount;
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
	
	public LocalDateTime getPaidAt() {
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
	
	public String getEmail() {
		return email;
	}
	
	public Boolean getEmailSent() {
		return emailSent;
	}
	
	public void setEmailSent(Boolean emailSent) {
		this.emailSent =emailSent;
	}	
	
	public String getAddress() {
		return address;
	}
	
	public String getCustomerName() {
		return customerName;
	}
	
	public String getGuestId() {
		return guestId;
	}
	
	public String getOrderToken() {
		return orderToken;
	}
	
	public String getPhonenumber() {
		return phonenumber;
	}
	
	public Boolean getStockReserved() {
		return stockReserved;	}
	
	public void setStockReserved(Boolean stockReserved) {
		this.stockReserved = stockReserved;
	}
	
	

}
