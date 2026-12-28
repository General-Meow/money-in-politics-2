package com.moneyinpolitics.webofpolitics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * The Web of Politics Backend Service
 * 
 * Spring Boot application for UK political finance network visualization platform.
 * Provides REST APIs for politician data, graph exploration, voting analysis,
 * community submissions, and integration with Neo4j graph database.
 * 
 * @author Paul (The Web of Politics Team)
 */
@SpringBootApplication(scanBasePackages = "com.moneyinpolitics")
public class WebofPoliticsApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebofPoliticsApplication.class, args);
        System.out.println("\n=== The Web of Politics Backend Started ===");
        System.out.println("Service: UK Political Finance Network Visualization Platform");
        System.out.println("API Version: 1.0.0\n");
    }

    /**
     * Configure CORS for cross-origin requests from frontend and scrapers
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                // allowedOrigins("*") is rejected when allowCredentials is true;
                // origin patterns are the supported way to combine the two.
                registry.addMapping("/**")
                    .allowedOriginPatterns("*")
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*")
                    .allowCredentials(true);
            }
        };
    }
}
