package com.moneyinpolitics.webofpolitics.config;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Neo4j driver configuration. The scaffold ships no Spring Data Neo4j,
 * so repositories use the official driver directly (Story 1.1).
 */
@Configuration
public class Neo4jConfig {

    @Bean(destroyMethod = "close")
    public Driver neo4jDriver(
            @Value("${spring.neo4j.uri:bolt://localhost:7687}") String uri,
            @Value("${spring.neo4j.authentication.username:neo4j}") String username,
            @Value("${spring.neo4j.authentication.password:password}") String password) {
        return GraphDatabase.driver(uri, AuthTokens.basic(username, password));
    }
}