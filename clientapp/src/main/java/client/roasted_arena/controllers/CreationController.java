package client.roasted_arena.controllers;

import client.roasted_arena.dto.*;
import client.roasted_arena.services.CreationApiService;
import client.roasted_arena.services.FeedbackApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

import static java.util.Collections.emptyList;

/**
 * Controller for Creation browsing and management
 */
@Controller
@RequiredArgsConstructor
public class CreationController {

    private final CreationApiService creationApiService;
    private final FeedbackApiService feedbackApiService;

    /**
     * Display paginated list of creations with filtering and sorting
     * 
     * @param page Page number (0-indexed)
     * @param size Items per page
     * @param sortField Field to sort by
     * @param direction Sort direction (ASC or DESC)
     * @param search Search query for title/owner
     * @param model Spring Model
     * @return Template name
     */
    @GetMapping("/creations")
    public String listCreations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(defaultValue = "createdAt") String sortField,
            @RequestParam(defaultValue = "DESC") String direction,
            @RequestParam(required = false) String search,
            Model model) {
        
        // Set active nav item
        model.addAttribute("isActive", "creations");
        
        // Fetch creations from backend API
        PageResponse<CreationResponse> pageData;
        
        if (search != null && !search.trim().isEmpty()) {
            // Search by query
            pageData = creationApiService.searchCreations(search, page, size);
        } else {
            // Get all with sorting
            pageData = creationApiService.getAllCreations(page, size, sortField, direction);
        }
        
        // Add data to model
        if (pageData != null) {
            model.addAttribute("creations", pageData.getContent());
            model.addAttribute("page", pageData);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", pageData.getTotalPages());
            model.addAttribute("totalElements", pageData.getTotalElements());
        } else {
            // Handle error - show empty list
            model.addAttribute("creations", emptyList());
            model.addAttribute("error", "Failed to load creations. Please try again later.");
        }
        
        // Add filter/sort params to model (for maintaining state)
        model.addAttribute("sortField", sortField);
        model.addAttribute("direction", direction);
        model.addAttribute("search", search);
        
        return "creations/list";
    }

    /**
     * Display detail of a single creation
     *
     * @param id ID of the creation
     * @param type Filter by type (null for all)
     * @param sortField Field to sort by
     * @param direction Sort direction (ASC or DESC)
     * @param page Page number (0-indexed)
     * @param size Items per page
     * @param model Spring Model
     * @return Template name
     */
    @GetMapping("/creations/{id}")
    public String getCreationDetail(
            @PathVariable("id") Integer id,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "createdAt") String sortField,
            @RequestParam(defaultValue = "DESC") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        model.addAttribute("isActive", "creations");

        try {
            // Fetch creation detail
            CreationDetailResponse creation = creationApiService.getCreationById(id);
            model.addAttribute("creation", creation);

            // Fetch feedbacks
            PageResponse<FeedbackResponse> feedbackPage = feedbackApiService.getFeedbacksByCreation(
                    id, type, sortField, direction, page, size);

            model.addAttribute("feedbackPage", feedbackPage);
            model.addAttribute("totalFeedbackPages", feedbackPage.getTotalPages());
            model.addAttribute("totalFeedbackElements", feedbackPage.getTotalElements());

            // Add new feedback form
            model.addAttribute("newFeedback", new CreateFeedbackRequest());

            // Send data to template
            model.addAttribute("currentType", type);
            model.addAttribute("currentSortField", sortField);
            model.addAttribute("currentDirection", direction);
            model.addAttribute("currentPage", page);

            return "creations/detail";

        } catch (Exception e) {
            model.addAttribute("error", "Could not load creation details.");
            return "redirect:/404";
        }
    }

    /**
     * Handle feedback submission for a creation
     *
     * @param id ID of the creation
     * @param request Feedback data
     * @return HTTP response
     */
    @PostMapping("/creations/{id}/feedback")
    @ResponseBody
    public ResponseEntity<?> handleFeedbackSubmission(
            @PathVariable("id") Integer id,
            @RequestBody CreateFeedbackRequest request) {

        try {
            FeedbackResponse newFeedback = feedbackApiService.createFeedback(id, request);

            return ResponseEntity.status(HttpStatus.CREATED).body(newFeedback);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "An unexpected error occurred."));
        }
    }

    /**
     * Display form for creating a new creation
     *
     * @param model Spring Model
     * @return Template name
     */
    @GetMapping("/creations/new")
    public String showCreationForm(Model model) {
        model.addAttribute("isActive", "submit");

        model.addAttribute("newCreation", new CreateCreationRequest());

        return "creations/form";
    }

    /**
     * Handle creation submission
     *
     * @param request Creation data
     * @param redirectAttributes Redirect attributes
     * @return HTTP response
     */
    @PostMapping("/creations")
    @ResponseBody
    public ResponseEntity<?> handleCreationSubmit(
            @RequestBody CreateCreationRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            CreationResponse newCreation = creationApiService.createCreation(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(newCreation);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "An unexpected error occurred."));
        }
    }
}
