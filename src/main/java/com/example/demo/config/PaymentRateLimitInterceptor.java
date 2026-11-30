package com.example.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.demo.service.RateLimiter;

@Component
public class PaymentRateLimitInterceptor implements HandlerInterceptor{

	private final RateLimiter rateLimiter;
	
	public PaymentRateLimitInterceptor(RateLimiter rateLimiter) {
		this.rateLimiter = rateLimiter;
	}
	@Override
	public boolean preHandle(
			HttpServletRequest request,
			HttpServletResponse response,
			Object handler) {
		
		if(rateLimiter.tryAcquire("payment:" + request.getRemoteAddr(), 10, 10*60_000L)) {
			return true;
		}
		response.setStatus(429);
		return false;
	}
	
	
	
}
