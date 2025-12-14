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
 * DTO for detailed feedback response
 * Includes additional fields like IP address and client token
 * Used for admin/detailed views
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Detailed feedback response including sensitive tracking data (admin view)")
public class FeedbackDetailResponse {

    @Schema(description = "Unique identifier of the feedback", example = "1")
    private Integer id;
    
    @Schema(description = "ID of the creation this feedback belongs to", example = "1")
    private Integer creationId;
    
    @Schema(description = "Type of feedback", example = "ROASTING")
    private FeedbackType type;
    
    @Schema(description = "Intensity level (1-5)", example = "4")
    private Integer feelLevel;
    
    @Schema(description = "The feedback content", example = "Great work but needs improvement")
    private String content;
    
    @Schema(description = "Name of the feedback author", example = "Jane Smith")
    private String authorName;
    
    @Schema(description = "Timestamp when feedback was created", example = "2025-11-07T12:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "IP address of the author (for tracking/spam prevention)", example = "192.168.1.100")
    private String ipAddress;
    
    @Schema(description = "Client token for session tracking", example = "abc123xyz456")
    private String clientToken;

    /**
     * Convert Feedback entity to FeedbackDetailResponse DTO
     * 
     * @param feedback The feedback entity
     * @return FeedbackDetailResponse DTO
     */
    public static FeedbackDetailResponse fromEntity(Feedback feedback) {
        return FeedbackDetailResponse.builder()
                .id(feedback.getId())
                .creationId(feedback.getCreation().getId())
                .type(feedback.getType())
                .feelLevel(feedback.getFeelLevel())
                .content(feedback.getContent())
                .authorName(feedback.getAuthorName())
                .ipAddress(feedback.getIpAddress())
                .clientToken(feedback.getClientToken())
                .createdAt(feedback.getCreatedAt())
                .build();
    }
}

