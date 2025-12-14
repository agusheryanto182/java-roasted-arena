package server.roasted_arena.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import server.roasted_arena.models.Creation;

import java.util.List;
import java.util.stream.Collectors;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CreationDetailResponse extends CreationResponse {
    
    @Schema(description = "Preview of recent feedbacks (max 5), sorted by newest first")
    private List<FeedbackResponse> recentFeedbacks;
    
    @Schema(description = "Indicates if there are more feedbacks beyond the preview", example = "true")
    private boolean hasMoreFeedbacks;

    public static CreationDetailResponse fromEntity(Creation creation) {
        CreationResponse baseResponse = CreationResponse.fromEntity(creation);
        
        int totalFeedbacks = creation.getFeedbacks().size();
        
        List<FeedbackResponse> recentFeedbackPreview = creation.getFeedbacks().stream()
                .sorted((f1, f2) -> f2.getCreatedAt().compareTo(f1.getCreatedAt()))
                .limit(5)
                .map(FeedbackResponse::fromEntity)
                .collect(Collectors.toList());
        
        boolean hasMore = totalFeedbacks > 5;

        return CreationDetailResponse.builder()
                .id(baseResponse.getId())
                .ownerName(baseResponse.getOwnerName())
                .title(baseResponse.getTitle())
                .description(baseResponse.getDescription())
                .cover(baseResponse.getCover())
                .link(baseResponse.getLink())
                .createdAt(baseResponse.getCreatedAt())
                .feedbackCount(baseResponse.getFeedbackCount())
                .roastingCount(baseResponse.getRoastingCount())
                .tostingCount(baseResponse.getTostingCount())
                .averageRoastingLevel(baseResponse.getAverageRoastingLevel())
                .averageTostingLevel(baseResponse.getAverageTostingLevel())
                .recentFeedbacks(recentFeedbackPreview)
                .hasMoreFeedbacks(hasMore)
                .build();
    }
}