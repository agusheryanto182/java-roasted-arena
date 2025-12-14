package client.roasted_arena.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Base service for API client operations
 * Provides common methods for making HTTP requests to backend API
 */
@Service
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class ApiClientService {

    protected final WebClient webClient;

    /**
     * Perform GET request and return response
     * 
     * @param uri The API endpoint URI
     * @param responseType Class type for response
     * @return Response object or null if error
     */
    protected <T> T get(String uri, Class<T> responseType) {
        try {
            log.info("GET request to: {}", uri);
            return webClient.get()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(responseType)
                    .block();
        } catch (WebClientResponseException e) {
            log.error("API Error - Status: {}, Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error during GET request: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Perform GET request for generic types (e.g., PageResponse)
     * 
     * @param uri The API endpoint URI
     * @param responseType ParameterizedTypeReference for generic types
     * @return Response object or null if error
     */
    protected <T> T get(String uri, ParameterizedTypeReference<T> responseType) {
        try {
            log.info("GET request to: {}", uri);
            return webClient.get()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(responseType)
                    .block();
        } catch (WebClientResponseException e) {
            log.error("API Error - Status: {}, Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error during GET request: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Perform POST request
     * 
     * @param uri The API endpoint URI
     * @param requestBody Request payload
     * @param responseType Class type for response
     * @return Response object or null if error
     */
    protected <T, R> R post(String uri, T requestBody, Class<R> responseType) {
        try {
            log.info("POST request to: {}", uri);
            return webClient.post()
                    .uri(uri)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(responseType)
                    .block();
        } catch (WebClientResponseException e) {
            log.error("API Error - Status: {}, Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error during POST request: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Perform PUT request
     * 
     * @param uri The API endpoint URI
     * @param requestBody Request payload
     * @param responseType Class type for response
     * @return Response object or null if error
     */
    protected <T, R> R put(String uri, T requestBody, Class<R> responseType) {
        try {
            log.info("PUT request to: {}", uri);
            return webClient.put()
                    .uri(uri)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(responseType)
                    .block();
        } catch (WebClientResponseException e) {
            log.error("API Error - Status: {}, Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error during PUT request: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Perform DELETE request
     * 
     * @param uri The API endpoint URI
     * @return true if successful, false otherwise
     */
    protected boolean delete(String uri) {
        try {
            log.info("DELETE request to: {}", uri);
            webClient.delete()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            return true;
        } catch (WebClientResponseException e) {
            log.error("API Error - Status: {}, Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return false;
        } catch (Exception e) {
            log.error("Unexpected error during DELETE request: {}", e.getMessage());
            return false;
        }
    }
}

