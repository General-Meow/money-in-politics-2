package com.moneyinpolitics.webofpolitics.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security Configuration - Basic auth for development, JWT/Session for
 * production (NFR3).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  /**
   * Password encoder for user credentials.
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * Configure HTTP security rules.
   *
   * <p>{@code /error} must be permitted: Spring MVC forwards every error
   * response through the ERROR dispatch to {@code /error}, and if that path
   * requires authentication the security filter chain replaces the original
   * status (400/404/...) with a 403 and an empty body.
   */
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable()) // Disable CSRF for API-first design
        .authorizeHttpRequests(
            auth -> auth
                // All APIs open (public data). /error stays reachable so the
                // original error status survives the ERROR dispatch.
                .requestMatchers("/api/**", "/error").permitAll()
                .requestMatchers("/health", "/actuator/**").permitAll() // Health checks
                .anyRequest().authenticated()) // Admin/moderator routes require auth
        .headers(headers -> headers.frameOptions(frame -> frame.disable())); // Prevent clickjacking

    return http.build();
  }
}