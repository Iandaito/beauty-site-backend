package com.example.demo.service;

public class OutOfStockException extends RuntimeException {
	
	private static final long serialVersionUID =1L;
	
	public OutOfStockException(String productName) {
		super("「" + productName +"」の在庫が不足しています。数量を減らしてください。");
	}

}
