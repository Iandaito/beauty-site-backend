package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.example.demo.repository.ProductRepository;

@SpringBootApplication
@EnableScheduling
public class BeautysiteApplication {

	public static void main(String[] args) {
		SpringApplication.run(BeautysiteApplication.class, args);
	}

	@Bean
	CommandLineRunner checkDatabase(
			ProductRepository productRepository) {
		
		return args ->{
			productRepository.findAll()
				.forEach(product ->{
					System.out.println(
							"商品名："+product.getName()
							+"/ 価格："+ product.getPrice()
							+"円 / 在庫"+product.getStock()
							);
				});
		};
	}
}
