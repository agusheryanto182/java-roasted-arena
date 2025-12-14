package client.roasted_arena.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating new creation
 * Request payload for POST /api/creations
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateCreationRequest {
    
    private String ownerName;
    private String title;
    private String description;
    private String cover;
    private String link;
}

