package server.roasted_arena.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import server.roasted_arena.models.Creation;
import server.roasted_arena.models.Feedback;
import server.roasted_arena.models.FeedbackType;

import java.time.LocalDateTime;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CreationResponse {

    @Schema(description = "Unique identifier of the creation", example = "1")
    private Integer id;
    
    @Schema(description = "Name of the creation owner", example = "John Doe")
    private String ownerName;
    
    @Schema(description = "Title of the creation", example = "My Awesome Website Design")
    private String title;
    
    @Schema(description = "Description of the creation", example = "A modern landing page with glassmorphism effects")
    private String description;
    
    @Schema(description = "URL to the cover image", example = "https://example.com/cover.jpg")
    private String cover;
    
    @Schema(description = "URL to the creation/project", example = "https://example.com/project")
    private String link;
    
    @Schema(description = "Timestamp when the creation was created", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Total number of feedbacks (roastings + tostings)", example = "80")
    private int feedbackCount;
    
    @Schema(description = "Total count of ROASTING type feedbacks", example = "42")
    private long roastingCount;
    
    @Schema(description = "Total count of TOSTING type feedbacks", example = "38")
    private long tostingCount;
    
    @Schema(description = "Average feel level for ROASTING feedbacks (1-5)", example = "3.5")
    private double averageRoastingLevel;
    
    @Schema(description = "Average feel level for TOSTING feedbacks (1-5)", example = "4.2")
    private double averageTostingLevel;

    public static CreationResponse fromEntity(Creation creation) {
        List<Feedback> roastings = creation.getFeedbacks().stream()
                .filter(f -> f.getType() == FeedbackType.ROASTING)
                .toList();

        double avgRoasting = roastings.stream()
                .mapToInt(Feedback::getFeelLevel)
                .average()
                .orElse(0.0);

        List<Feedback> tostings = creation.getFeedbacks().stream()
                .filter(f -> f.getType() == FeedbackType.TOSTING)
                .toList();

        double avgTosting = tostings.stream()
                .mapToInt(Feedback::getFeelLevel)
                .average()
                .orElse(0.0);

        return CreationResponse.builder()
                .id(creation.getId())
                .ownerName(creation.getOwnerName())
                .title(creation.getTitle())
                .description(creation.getDescription())
                .cover(creation.getCover())
                .link(creation.getLink())
                .createdAt(creation.getCreatedAt())
                .feedbackCount(creation.getFeedbacks() != null ? creation.getFeedbacks().size() : 0)
                .roastingCount(roastings.size())
                .tostingCount(tostings.size())
                .averageRoastingLevel(avgRoasting)
                .averageTostingLevel(avgTosting)
                .build();
    }
}