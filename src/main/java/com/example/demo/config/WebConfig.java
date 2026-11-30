package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
public class WebConfig implements WebMvcConfigurer {

	private final PaymentRateLimitInterceptor paymentRateLimitInterceptor;
	
	public WebConfig(PaymentRateLimitInterceptor paymentRateLimitInterceptor) {
		this.paymentRateLimitInterceptor = paymentRateLimitInterceptor;
	}
	
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(paymentRateLimitInterceptor)
			.addPathPatterns("/api/payment/create");
	}
	
}
