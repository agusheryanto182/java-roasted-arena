package client.roasted_arena.services;

import client.roasted_arena.dto.CreateCreationRequest;
import client.roasted_arena.dto.CreationDetailResponse;
import client.roasted_arena.dto.CreationResponse;
import client.roasted_arena.dto.PageResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Service for Creation-related API calls to backend
 * Handles all HTTP communication with /api/creations endpoints
 */
@Service
@Slf4j
public class CreationApiService extends ApiClientService {

    public CreationApiService(WebClient webClient) {
        super(webClient);
    }

    /**
     * Get paginated list of creations
     * 
     * @param page Page number (0-indexed)
     * @param size Items per page
     * @param sortField Field to sort by (default: createdAt)
     * @param direction Sort direction (ASC or DESC)
     * @return PageResponse with creations or null if error
     */
    public PageResponse<CreationResponse> getAllCreations(int page, int size, String sortField, String direction) {
        // Build URI with query parameters
        String uri = UriComponentsBuilder.fromPath("/api/creations")
                .queryParam("page", page)
                .queryParam("size", size)
                .queryParam("sortField", sortField)
                .queryParam("direction", direction)
                .toUriString();

        log.info("Fetching creations - page: {}, size: {}, sort: {} {}", page, size, sortField, direction);

        // Use ParameterizedTypeReference for generic types
        return get(uri, new ParameterizedTypeReference<PageResponse<CreationResponse>>() {});
    }

    /**
     * Get paginated list of creations with default sorting
     * 
     * @param page Page number
     * @param size Items per page
     * @return PageResponse with creations or null if error
     */
    public PageResponse<CreationResponse> getAllCreations(int page, int size) {
        return getAllCreations(page, size, "createdAt", "DESC");
    }

    /**
     * Get creation detail by ID
     * 
     * @param id Creation ID
     * @return CreationDetailResponse or null if not found/error
     */
    public CreationDetailResponse getCreationById(Integer id) {
        String uri = "/api/creations/" + id;
        log.info("Fetching creation details for id: {}", id);
        return get(uri, CreationDetailResponse.class);
    }

    /**
     * Create new creation
     * 
     * @param request Creation data
     * @return Created CreationResponse or null if error
     */
    public CreationResponse createCreation(CreateCreationRequest request) {
        String uri = "/api/creations";
        log.info("Creating new creation: {}", request.getTitle());
        return post(uri, request, CreationResponse.class);
    }

    /**
     * Search creations by title or owner name
     * 
     * @param query Search query
     * @param page Page number
     * @param size Items per page
     * @return PageResponse with matching creations or null if error
     */
    public PageResponse<CreationResponse> searchCreations(String query, int page, int size) {
        String uri = UriComponentsBuilder.fromPath("/api/creations")
                .queryParam("page", page)
                .queryParam("size", size)
                .queryParam("title", query)
                .toUriString();

        log.info("Searching creations with query: {}", query);
        return get(uri, new ParameterizedTypeReference<PageResponse<CreationResponse>>() {});
    }
}

