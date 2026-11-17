package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_items")
public class OrderItem {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private Integer productId;
	
	private String productName;
	
	private Long unitPrice;
	
	private Integer quantity;
	
	private Long subtotal;
	
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name ="order_id")
	private PurchaseOrder order;
	
	public OrderItem() {}
	
	public OrderItem(
			Integer productId,
			String productName,
			Long unitPrice,
			Integer quantity,
			Long subtotal) {
		
		this.productId=productId;
		this.productName=productName;
		this.unitPrice=unitPrice;
		this.quantity=quantity;
		this.subtotal=subtotal;
	}
	
	public String getProductName(){
		return productName;
	}
	
	public Long getUnitPrice() {
		return unitPrice;
	}	
	public Integer getProductId() {
		return productId;
	}
	
	public Integer getQuantity() {
		return quantity;
	}
	
	public Long getSubtotal() {
		return subtotal;
	}
	
	public void setOrder(PurchaseOrder order) {
		this.order=order;
	}
}
