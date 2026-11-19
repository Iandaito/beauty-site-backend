package com.example.demo.controller;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class SecurityController {

	@GetMapping("/api/csrf")
	public CsrfToken csrf(
			CsrfToken csrfToken) {
		return csrfToken;
	}
	
	@GetMapping("/api/admin/me")
	public Map<String, String>me(
			Authentication authentication){
		 
		return Map.of(
				"usename",
				authentication.getName(),
				"role",
				"ADMIN");
	}
	
}
