package server.roasted_arena.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.roasted_arena.dto.CreateCreationRequest;
import server.roasted_arena.dto.CreationDetailResponse;
import server.roasted_arena.dto.CreationResponse;
import server.roasted_arena.dto.PageResponse;
import server.roasted_arena.exception.ErrorResponse;
import server.roasted_arena.services.CreationService;

/**
 * REST Controller for Creation operations
 * Handles HTTP requests for creation management
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
@Tag(name = "Creations", description = "Creation management APIs - Create and manage creations")
public class CreationController {

    private final CreationService creationService;

    /**
     * Create new feedback for a creation
     * POST /api/creations
     * 
     * @param request The creation data (validated)
     * @return CreationResponse with status 201 Created
     */
    @Operation(
        summary = "Create new creation",
        description = "Submit creation data to create a new creation."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Creation created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CreationResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid input - validation failed (check title, description, etc.)",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
    })
    @PostMapping("/creations")
    public ResponseEntity<CreationResponse> createCreation(
            @Parameter(description = "Creation data including ownerName, title, description, cover, and link", required = true)
            @Valid @RequestBody CreateCreationRequest request) {
        
        CreationResponse response = creationService.createCreation(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all creations with pagination
     * GET /api/creations
     * 
     * Query parameters:
     * - page: Page number (0-indexed, default: 0)
     * - size: Items per page (default: 10)
     * - ownerName: Filter by ownerName
     * - title: Filter by title
     * - sort: Sort field (default: createdAt)
     * - direction: Sort direction (ASC/DESC, default: DESC)
     * 
     * @param page Page number
     * @param size Items per page
     * @param ownerName Optional ownerName filter
     * @param title Optional title filter
     * @param sortField Sort field name
     * @param direction Sort direction
     * @return PageResponse with creations and pagination metadata
     */
    @Operation(
        summary = "Get all creations with pagination",
        description = "Retrieve paginated list of creations with optional filtering by ownerName and title and flexible sorting options."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved creations with pagination info",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = PageResponse.class)
            )
        ),
    })
    @GetMapping("/creations")
    public ResponseEntity<PageResponse<CreationResponse>> getAllCreations(
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "Filter by ownerName", example = "John Doe")
            @RequestParam(required = false) String ownerName,
            
            @Parameter(description = "Filter by title", example = "My Awesome Website Design")
            @RequestParam(required = false) String title,
            
            @Parameter(description = "Field to sort by", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortField,
            
            @Parameter(description = "Sort direction (ASC or DESC)", example = "DESC")
            @RequestParam(defaultValue = "DESC") String direction) {
        
        // Create Sort object
        Sort.Direction sortDirection = "ASC".equalsIgnoreCase(direction) 
            ? Sort.Direction.ASC 
            : Sort.Direction.DESC;
        Sort sort = Sort.by(sortDirection, sortField);

        // Create Pageable
        Pageable pageable = PageRequest.of(page, size, sort);
        
        // Get paginated results
        PageResponse<CreationResponse> response = creationService.getAllCreations(pageable);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get detailed creation by ID with feedback preview
     * GET /api/creations/{id}
     * 
     * Returns creation details including:
     * - Basic creation info (title, description, etc.)
     * - Statistics (feedback counts, averages)
     * - Preview of first 5 most recent feedbacks
     * - hasMoreFeedbacks flag (use GET /api/creations/{id}/feedbacks for full list)
     * 
     * @param id The creation ID
     * @return CreationDetailResponse with status 200 OK
     */
    @Operation(
        summary = "Get creation detail by ID with feedback preview",
        description = "Retrieve detailed information about a specific creation including statistics and a preview of the 5 most recent feedbacks. " +
                     "For full feedback list with pagination/filtering, use GET /api/creations/{id}/feedbacks endpoint."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved creation details",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CreationDetailResponse.class)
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
    @GetMapping("/creations/{id}")
    public ResponseEntity<CreationDetailResponse> getCreationById(
            @Parameter(description = "ID of the creation to retrieve", required = true, example = "1")
            @PathVariable Integer id) {
        
        CreationDetailResponse response = creationService.getCreationById(id);
        
        return ResponseEntity.ok(response);
    }
}

