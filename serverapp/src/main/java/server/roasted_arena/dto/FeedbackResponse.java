package server.roasted_arena.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import server.roasted_arena.models.Feedback;
import server.roasted_arena.models.FeedbackType;

import java.time.LocalDateTime;

/**
 * DTO for basic feedback response
 * Used for public-facing feedback lists
 * Does not include sensitive information like IP address or client token
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Feedback response - public view without sensitive data")
public class FeedbackResponse {

    @Schema(description = "Unique identifier of the feedback", example = "1")
    private Integer id;
    
    @Schema(description = "Type of feedback", example = "ROASTING")
    private FeedbackType type;
    
    @Schema(description = "Intensity level (1-5)", example = "4")
    private Integer feelLevel;
    
    @Schema(description = "The feedback content", example = "Great work but needs some improvement")
    private String content;
    
    @Schema(description = "Name of the feedback author", example = "Jane Smith")
    private String authorName;
    
    @Schema(description = "Timestamp when feedback was created", example = "2025-11-07T12:00:00")
    private LocalDateTime createdAt;

    /**
     * Convert Feedback entity to FeedbackResponse DTO
     * Excludes sensitive information
     * 
     * @param feedback The feedback entity
     * @return FeedbackResponse DTO
     */
    public static FeedbackResponse fromEntity(Feedback feedback) {
        return FeedbackResponse.builder()
                .id(feedback.getId())
                .type(feedback.getType())
                .feelLevel(feedback.getFeelLevel())
                .content(feedback.getContent())
                .authorName(feedback.getAuthorName())
                .createdAt(feedback.getCreatedAt())
                .build();
    }
}