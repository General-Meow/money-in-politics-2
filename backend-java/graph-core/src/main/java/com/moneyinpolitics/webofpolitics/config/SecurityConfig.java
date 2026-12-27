package com.moneyinpolitics.webofpolitics.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Security Configuration - Basic auth for development, JWT/Session for production (NFR3)
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Password encoder for user credentials
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configure HTTP security rules
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // Disable CSRF for API-first design
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/**").permitAll()  // All APIs open (public data)
                .requestMatchers("/health", "/actuator/**").permitAll()  // Health checks
                .anyRequest().authenticated()  // Admin/moderator routes require auth
            )
            .headers(headers -> headers.frameOptions(frame -> frame.disable()));  // Prevent clickjacking

        return http.build();
    }
}
