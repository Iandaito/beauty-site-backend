package com.example.demo.service;


import static org.assertj.core.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.example.demo.entity.OrderItem;
import com.example.demo.entity.Product;
import com.example.demo.entity.PurchaseOrder;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.PurchaseOrderRepository;


@SpringBootTest(properties = {
		"spring.mail.username=test@example.com",
		"spring.mail.password=dummy",
		"admin.username=admin",
		"admin.password=dummy",
		"stripe.secret-key=sk_test_dummy",
		"stripe.webhook-secret=whsec_dummy"
		})

@Testcontainers
class OrderServiceTest {
	
	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");
	
		@MockitoBean
		JavaMailSender mailSender;
		
		@Autowired OrderService orderService;
		@Autowired ProductRepository productRepository;
		@Autowired PurchaseOrderRepository orderRepository;
		
		private static final int PRODUCT_ID=100;
		
		@BeforeEach
		void setUp() {
			orderRepository.deleteAll();
			productRepository.deleteAll();
			productRepository.save(new Product(PRODUCT_ID,"テスト化粧水",1000L,2));
		}
		
		private PurchaseOrder newOrder() {
			PurchaseOrder order = new PurchaseOrder(
					1000L,"テスト","test@example.com","東京都","0900000000000",null);
			
			order.addItem(new OrderItem(PRODUCT_ID,"テスト化粧水",1000L,1,1000L));
			return order;
		}
		
		private int stock() {
			return productRepository
					.findById(PRODUCT_ID)
					.orElseThrow()
					.getStock();
		}
		
		@Test
		void prohibitSalingStock() throws Exception{
			int buyers =4;
			ExecutorService pool = Executors.newFixedThreadPool(buyers);
			CountDownLatch start =new CountDownLatch(1);
			
			List<Future<Boolean>>results = new ArrayList<>();
			for(int i= 0; i < buyers; i++ ) {
				results.add(pool.submit(()-> {
					start.await();
				try{
					orderService.reserveStockAndSave(newOrder());
					return true;
				}catch(OutOfStockException e){
					return false;
					}
				}));
				
			}
			
			start.countDown();
			
			int success = 0;
			
			for(Future<Boolean>result:results) {
				if(result.get())success++;
			}
			pool.shutdown();
			
			assertThat(success).isEqualTo(2);
			assertThat(stock()).isZero();
			assertThat(orderRepository.count()).isEqualTo(2);
			}
		
		@Test
		void expiredStock() {
			PurchaseOrder order = orderService.reserveStockAndSave(newOrder());
			assertThat(stock()).isEqualTo(1);
			
			orderService.cancelPendingOrder(order.getId(),"EXPIRED");
			orderService.cancelPendingOrder(order.getId(),"EXPIRED");
			
			assertThat(stock()).isEqualTo(2);
			assertThat(orderRepository
					.findById(order.getId())
					.orElseThrow()
					.getStatus())
			.isEqualTo("EXPIRED");
			
		}
		
		@Test
		void paymentIdempotency() {
			PurchaseOrder order = orderService.reserveStockAndSave(newOrder());
			order.setStripePaymentIntentId("pi_test_123");
			orderRepository.save(order);
			
			assertThat(orderService.completeOrder("pi_test_123")).isTrue();
			assertThat(orderService.completeOrder("pi_test_123")).isTrue();
			
			assertThat(stock()).isEqualTo(1);
			assertThat(orderRepository
					.findById(order.getId())
					.orElseThrow()
					.getStatus())
			.isEqualTo("PAID");
			
			
		}
		
		@Test
		void disableToOrder() {
			orderService.reserveStockAndSave(newOrder());
			orderService.reserveStockAndSave(newOrder());
			
			assertThatThrownBy(()-> orderService.reserveStockAndSave(newOrder()))
				.isInstanceOf(OutOfStockException.class);
			assertThat(stock()).isZero();
		
		}
		
		
}
