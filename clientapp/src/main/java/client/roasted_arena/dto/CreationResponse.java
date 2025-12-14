package client.roasted_arena.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for Creation response from backend API
 * Used in list views
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreationResponse {
    
    private Integer id;
    private String ownerName;
    private String title;
    private String description;
    private String cover;
    private String link;
    private LocalDateTime createdAt;
    private int feedbackCount;
    
    private long roastingCount;
    private long tostingCount;
    private double averageRoastingLevel;
    private double averageTostingLevel;
}

