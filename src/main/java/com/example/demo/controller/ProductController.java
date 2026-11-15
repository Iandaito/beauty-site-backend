package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;

@CrossOrigin(origins ="http://localhost:5173")
@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductRepository productRepository;
	
	public ProductController(ProductRepository productRepository) {
		this.productRepository =productRepository;
	}
	
	@GetMapping
	public List<Product>getProducts(){
		return productRepository.findAll();
	}
}
