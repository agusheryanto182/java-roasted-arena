package client.roasted_arena.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for Feedback response from backend API
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackResponse {
    
    private Integer id;
    private String type; // ROASTING or TOSTING
    private int feelLevel;
    private String content;
    private String authorName;
    private LocalDateTime createdAt;
}

