package com.example.demo.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.ProductUpdataRequest;
import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

	private final ProductRepository productRepository;
	
	public AdminProductController(
			ProductRepository productRepository) {
		
		this.productRepository = productRepository;
	} 
	
	
	@PutMapping("/{id}")
	public Product updateProduct(
			@PathVariable Integer id,
			@Valid @RequestBody ProductUpdataRequest request) {
	
	Product product =
	productRepository.findById(id)
		.orElseThrow(()->
				new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"商品が見つかりません"
						)
				);
	product.setName(request.name());
	product.setPrice(request.price());
	product.setStock(request.stock());
	
	return productRepository.save(product);
	
	}
}
