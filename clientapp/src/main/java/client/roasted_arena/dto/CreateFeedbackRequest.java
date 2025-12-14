package client.roasted_arena.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating new feedback
 * Request payload for POST /api/creations/{id}/feedbacks
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateFeedbackRequest {
    
    private String type; // ROASTING or TOSTING
    private int feelLevel;
    private String content;
    private String authorName;
}

