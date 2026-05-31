package com.recruitment.cv_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	    http
	        .csrf(AbstractHttpConfigurer::disable)
	        .cors(cors -> {})
	        .authorizeHttpRequests(auth -> auth
	            .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
	            .requestMatchers("/actuator/**").permitAll()
	            .anyRequest().authenticated()
	        )
	        .oauth2ResourceServer(oauth2 -> oauth2
	            .jwt(jwt -> {})
	            .bearerTokenResolver(bearerTokenResolver())  // ← AJOUTER
	        );
	    
	    return http.build();
	}

	@Bean
	public DefaultBearerTokenResolver bearerTokenResolver() {
	    DefaultBearerTokenResolver resolver = new DefaultBearerTokenResolver();
	    resolver.setAllowUriQueryParameter(true);  // ← Permettre token en URL
	    return resolver;
	}
}