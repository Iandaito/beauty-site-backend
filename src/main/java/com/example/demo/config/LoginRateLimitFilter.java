package com.example.demo.config;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.filter.OncePerRequestFilter;

import com.example.demo.service.RateLimiter;


public class LoginRateLimitFilter extends OncePerRequestFilter{
	
	private final RateLimiter rateLimiter;
	
	public LoginRateLimitFilter(RateLimiter rateLimiter) {
		this.rateLimiter = rateLimiter;
	}
	
	static String key(HttpServletRequest request) {
		return "login;" + request.getRemoteAddr();
	}
	
	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain chain) throws ServletException, IOException{
		
		boolean isLogin = "POST".equals(request.getMethod())
			&&"/api/admin/login".equals(request.getServletPath());
		
		if(isLogin && !rateLimiter.tryAcquire(key(request),3,30*60_000L)) {
			response.setStatus(429);
			return;
		}
		chain.doFilter(request, response);
	}

}
