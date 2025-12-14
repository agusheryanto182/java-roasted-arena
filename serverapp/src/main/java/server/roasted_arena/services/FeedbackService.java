package server.roasted_arena.services;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Pageable;
import server.roasted_arena.dto.CreateFeedbackRequest;
import server.roasted_arena.dto.FeedbackResponse;
import server.roasted_arena.dto.PageResponse;
import server.roasted_arena.models.FeedbackType;

/**
 * Service interface for Feedback operations
 * Handles business logic for feedback management
 */
public interface FeedbackService {

    /**
     * Create new feedback for a creation
     * Automatically captures IP address and generates client token
     * 
     * @param creationId The ID of the creation to give feedback on
     * @param request The feedback data
     * @param httpRequest The HTTP request (for IP extraction)
     * @return FeedbackResponse DTO
     */
    FeedbackResponse createFeedback(Integer creationId, CreateFeedbackRequest request, HttpServletRequest httpRequest);

    /**
     * Get all feedbacks for a specific creation
     * Optional filtering by type and pagination
     * 
     * @param creationId The ID of the creation
     * @param type Optional feedback type filter (ROASTING or TOSTING)
     * @param pageable Pageable object
     * @return PageResponse of FeedbackResponse DTOs
     */
    PageResponse<FeedbackResponse> getFeedbacksByCreation(Integer creationId, FeedbackType type, Pageable pageable);
}

