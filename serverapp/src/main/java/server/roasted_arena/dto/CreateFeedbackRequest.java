package server.roasted_arena.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import server.roasted_arena.models.FeedbackType;

/**
 * DTO for creating new feedback
 * Contains validation rules for all required fields
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request body for creating new feedback")
public class CreateFeedbackRequest {

    @Schema(description = "Type of feedback - ROASTING (critical) or TOSTING (appreciative)", 
            example = "ROASTING", 
            required = true)
    @NotNull(message = "Feedback type is required")
    private FeedbackType type;

    @Schema(description = "Intensity level of the feedback (1=lowest, 5=highest)", 
            example = "4", 
            minimum = "1", 
            maximum = "5", 
            required = true)
    @NotNull(message = "Feel level is required")
    @Min(value = 1, message = "Feel level must be at least 1")
    @Max(value = 5, message = "Feel level must be at most 5")
    private Integer feelLevel;

    @Schema(description = "The actual feedback content", 
            example = "Great design but the color scheme needs improvement. Consider using more contrasting colors.", 
            minLength = 10, 
            maxLength = 10000, 
            required = true)
    @NotBlank(message = "Feedback content is required")
    @Size(min = 10, max = 10000, message = "Content must be between 10 and 10000 characters")
    private String content;

    @Schema(description = "Name of the person giving feedback", 
            example = "Jane Smith", 
            maxLength = 50, 
            required = true)
    @NotBlank(message = "Author name is required")
    @Size(max = 50, message = "Author name must not exceed 50 characters")
    private String authorName;
}