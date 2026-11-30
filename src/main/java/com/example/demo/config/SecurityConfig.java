package com.example.demo.config;

import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.example.demo.service.RateLimiter;

@Configuration
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder(){
		
		return new BCryptPasswordEncoder();
		
	}
	
	@Bean
	public UserDetailsService userDetailsService(
			
			@Value("${admin.username}")
			String username,
			
			@Value("${admin.password}")
			String password,
			
			PasswordEncoder passwordEncoder
			
			){
		UserDetails admin =
				User.withUsername(username)
				
				.password(
						passwordEncoder.encode(password)
						)
				.roles("ADMIN")
				
				.build();
				
		return new InMemoryUserDetailsManager(
				admin
				);
		
			}
	
	@Bean
	public SecurityFilterChain securityFilterChain(
			HttpSecurity http,
			RateLimiter rateLimiter
	) throws Exception{
		
		http
			.addFilterBefore(
					new LoginRateLimitFilter(rateLimiter),
					UsernamePasswordAuthenticationFilter.class)
			.cors(Customizer.withDefaults())
			.csrf(csrf ->
		       csrf
		        .ignoringRequestMatchers(
		                "/api/stripe/webhook"
		            )
				)
			
			.authorizeHttpRequests(auth -> auth
					
					.requestMatchers(
							"/api/csrf",
							"/api/admin/login"
							)
					.permitAll()
					
					.requestMatchers(
							"/api/admin/**"
							)
					.hasRole("ADMIN")
					
					.anyRequest()
					.permitAll()
					)
			
			.formLogin(form ->form
					
					.loginProcessingUrl(
							"/api/admin/login"
							)
					.successHandler(
							(request,response,authentication) -> {
								rateLimiter.reset(LoginRateLimitFilter.key(request));
								response.setStatus(
										HttpServletResponse.SC_OK
										);
							}
							)
					.failureHandler(
							(request,response,authentication)->{
								response.sendError(
										HttpServletResponse.SC_UNAUTHORIZED
										);
							}
									)
			.permitAll()
				)
			
			.logout(logout -> logout
					.logoutUrl("/api/admin/logout"
							)

					.logoutSuccessHandler(
							(request, response, authentication)-> {
								
								response.setStatus(
										HttpServletResponse.SC_OK
										);
							}
							)
					)
			.exceptionHandling(exception ->
			
				exception.authenticationEntryPoint(
						(request, response, authException)->
						
							response.sendError(
									HttpStatus.UNAUTHORIZED.value()
									)
						)
				);
		return http.build();
		
	}
	
	@Bean
	public CorsConfigurationSource corsConfigurationSource()
		 {
		
		CorsConfiguration configuration =
				new CorsConfiguration();
		
		configuration.setAllowedOrigins(
				List.of("http://localhost:5173")
				);
		
		configuration.setAllowedMethods(
				List.of(
						"GET",
						"POST",
						"PUT",
						"DELETE",
						"OPTIONS")
				
				);
		configuration.setAllowedHeaders(
				List.of("*")
				);
		
		configuration.setAllowCredentials(true);
		
		UrlBasedCorsConfigurationSource source =
				new UrlBasedCorsConfigurationSource();
		
		source.registerCorsConfiguration(
				"/**",
				configuration);
		
		return source;
	}
	
	
	
	
}
