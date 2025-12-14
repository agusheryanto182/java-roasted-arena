package client.roasted_arena.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

/**
 * Configuration class for API client setup
 * Configures WebClient for communication with backend REST API
 */
@Configuration
public class ApiConfig {

    // Base URL for backend API from application.yaml
    @Value("${api.base-url}")
    private String apiBaseUrl;

    /**
     * Creates and configures WebClient bean for API calls
     * 
     * Features:
     * - Timeout configuration (30 seconds)
     * - Default headers (JSON content type)
     * - Base URL setup
     * 
     * @return Configured WebClient instance
     */
    @Bean
    @SuppressWarnings("null")
    public WebClient webClient() {
        // Configure HTTP client with timeout
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(30));

        return WebClient.builder()
                .baseUrl(apiBaseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}

