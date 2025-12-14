package server.roasted_arena.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.roasted_arena.dto.CreateFeedbackRequest;
import server.roasted_arena.dto.FeedbackResponse;
import server.roasted_arena.dto.PageResponse;
import server.roasted_arena.exception.ErrorResponse;
import server.roasted_arena.models.FeedbackType;
import server.roasted_arena.services.FeedbackService;

/**
 * REST Controller for Feedback operations
 * Handles HTTP requests for feedback management
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
@Tag(name = "Feedbacks", description = "Feedback management APIs - Create and manage feedback (roasting/tosting) for creations")
public class FeedbackController {

    private final FeedbackService feedbackService;

    /**
     * Create new feedback for a creation
     * POST /api/creations/{creationId}/feedbacks
     * 
     * @param creationId The ID of the creation to give feedback on
     * @param request The feedback data (validated)
     * @param httpRequest HTTP request for IP capture
     * @return FeedbackResponse with status 201 Created
     */
    @Operation(
        summary = "Create new feedback",
        description = "Submit feedback (roasting or tosting) for a creation. IP address and client token are automatically captured for tracking purposes."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Feedback created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = FeedbackResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid input - validation failed (check feelLevel, content length, etc.)",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Creation not found",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PostMapping("/creations/{creationId}/feedbacks")
    public ResponseEntity<FeedbackResponse> createFeedback(
            @Parameter(description = "ID of the creation to give feedback on", required = true, example = "1")
            @PathVariable Integer creationId,
            
            @Parameter(
                description = "Feedback data including type (ROASTING/TOSTING), feel level (1-5), content, and author name",
                required = true
            )
            @Valid @RequestBody CreateFeedbackRequest request,
            
            HttpServletRequest httpRequest) {
        
        FeedbackResponse response = feedbackService.createFeedback(creationId, request, httpRequest);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all feedbacks for a specific creation
     * GET /api/creations/{creationId}/feedbacks
     * 
     * Optional query parameters:
     * - type: Filter by ROASTING or TOSTING
     * - sort: Sort field (default: createdAt)
     * - direction: Sort direction (ASC/DESC, default: DESC)
     * 
     * @param creationId The ID of the creation
     * @param type Optional feedback type filter
     * @param sortField Sort field name
     * @param direction Sort direction
     * @return List of FeedbackResponse with status 200 OK
     */
    @Operation(
        summary = "Get all feedbacks for a creation",
        description = "Retrieve all feedbacks for a specific creation with optional filtering by type (ROASTING/TOSTING) and flexible sorting options."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved feedbacks (may be empty list)",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = FeedbackResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Creation not found",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @GetMapping("/creations/{creationId}/feedbacks")
    public ResponseEntity<PageResponse<FeedbackResponse>> getFeedbacksByCreation(
            @Parameter(description = "ID of the creation", required = true, example = "1")
            @PathVariable Integer creationId,
            
            @Parameter(description = "Filter by feedback type (ROASTING or TOSTING)", example = "ROASTING")
            @RequestParam(required = false) FeedbackType type,
            
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "Field to sort by", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortField,
            
            @Parameter(description = "Sort direction (ASC or DESC)", example = "DESC")
            @RequestParam(defaultValue = "DESC") String direction) {
        
        // Create Sort object
        Sort.Direction sortDirection = "ASC".equalsIgnoreCase(direction) 
            ? Sort.Direction.ASC 
            : Sort.Direction.DESC;
        Sort sort = Sort.by(sortDirection, sortField);

        Pageable pageable = PageRequest.of(page, size, sort);
        
        PageResponse<FeedbackResponse> response = feedbackService.getFeedbacksByCreation(creationId, type, pageable);
        
        return ResponseEntity.ok(response);
    }
}

