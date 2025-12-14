package server.roasted_arena.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity model for creations table
 * Represents a content creation that can receive feedback
 */
@Entity
@Table(name = "creations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Creation {
    
    // Primary key with auto increment
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    // Owner's name - required field
    @Column(name = "owner_name", nullable = false, length = 50)
    private String ownerName;
    
    // Title of the creation - required field
    @Column(nullable = false, length = 255)
    private String title;
    
    // Description of the creation - required field
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    
    // Cover image URL or path - optional field
    @Column(columnDefinition = "TEXT")
    private String cover;
    
    // External link to the creation - optional field
    @Column(columnDefinition = "TEXT")
    private String link;
    
    // Timestamp when creation was created
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // One creation can have many feedbacks
    // Cascade all operations to feedbacks
    // When creation is deleted, all related feedbacks are also deleted
    @OneToMany(mappedBy = "creation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Feedback> feedbacks = new ArrayList<>();
    
    /**
     * Helper method to add feedback to this creation
     * Maintains bidirectional relationship
     */
    public void addFeedback(Feedback feedback) {
        feedbacks.add(feedback);
        feedback.setCreation(this);
    }
    
    /**
     * Helper method to remove feedback from this creation
     * Maintains bidirectional relationship
     */
    public void removeFeedback(Feedback feedback) {
        feedbacks.remove(feedback);
        feedback.setCreation(null);
    }
}

