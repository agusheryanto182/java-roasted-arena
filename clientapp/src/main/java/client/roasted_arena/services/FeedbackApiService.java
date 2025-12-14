package client.roasted_arena.services;

import client.roasted_arena.dto.CreateFeedbackRequest;
import client.roasted_arena.dto.FeedbackResponse;
import client.roasted_arena.dto.PageResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Service for Feedback-related API calls to backend
 * Handles all HTTP communication with /api/creations/{id}/feedbacks endpoints
 */
@Service
@Slf4j
public class FeedbackApiService extends ApiClientService {

    public FeedbackApiService(WebClient webClient) {
        super(webClient);
    }

    /**
     * Get feedbacks for a creation with pagination and filtering
     * 
     * @param creationId Creation ID
     * @param type Filter by type (ROASTING, TOSTING, or null for all)
     * @param sortField Field to sort by
     * @param direction Sort direction (ASC or DESC)
     * @param page Page number
     * @param size Items per page
     * @return PageResponse with feedbacks or null if error
     */
    public PageResponse<FeedbackResponse> getFeedbacksByCreation(
            Integer creationId, 
            String type, 
            String sortField, 
            String direction,
            int page,
            int size) {
        
        // Build URI with query parameters
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/api/creations/" + creationId + "/feedbacks")
                .queryParam("page", page)
                .queryParam("size", size)
                .queryParam("sortField", sortField)
                .queryParam("direction", direction);
        
        // Add type filter if provided
        if (type != null && !type.isEmpty()) {
            builder.queryParam("type", type);
        }
        
        String uri = builder.toUriString();
        
        log.info("Fetching feedbacks for creation {}, type: {}, sort: {} {}", 
                creationId, type, sortField, direction);
        
        return get(uri, new ParameterizedTypeReference<PageResponse<FeedbackResponse>>() {});
    }

    /**
     * Get feedbacks for a creation with default settings
     * 
     * @param creationId Creation ID
     * @param page Page number
     * @param size Items per page
     * @return PageResponse with feedbacks or null if error
     */
    public PageResponse<FeedbackResponse> getFeedbacksByCreation(Integer creationId, int page, int size) {
        return getFeedbacksByCreation(creationId, null, "createdAt", "DESC", page, size);
    }

    /**
     * Create new feedback for a creation
     * 
     * @param creationId Creation ID
     * @param request Feedback data
     * @return Created FeedbackResponse or null if error
     */
    public FeedbackResponse createFeedback(Integer creationId, CreateFeedbackRequest request) {
        String uri = "/api/creations/" + creationId + "/feedbacks";
        log.info("Creating feedback for creation {}: type={}, author={}", 
                creationId, request.getType(), request.getAuthorName());
        return post(uri, request, FeedbackResponse.class);
    }
}

