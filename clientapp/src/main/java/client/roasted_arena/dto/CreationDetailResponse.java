package client.roasted_arena.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for detailed Creation response from backend API
 * Extends CreationResponse and adds feedback preview
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class CreationDetailResponse extends CreationResponse {
    
    private List<FeedbackResponse> recentFeedbacks;
    
    private boolean hasMoreFeedbacks;
}

