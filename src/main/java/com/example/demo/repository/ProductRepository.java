package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Product;

public interface ProductRepository 
			extends JpaRepository<Product,Integer>{

	@Modifying
	@Query("UPDATE Product p SET p.stock = p.stock - :quantity WHERE p.id = :id AND p.stock >= :quantity")
	int decreaseStockIfAvailable(@Param("id") Integer id, @Param("quantity") Integer quantity);
	
	@Modifying
	@Query("UPDATE Product p SET p.stock = p.stock + :quantity WHERE p.id = :id")
	int increaseStock(@Param("id") Integer id, @Param("quantity") Integer quantity);
	
	
	
}
