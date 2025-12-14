package server.roasted_arena.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entity model for feedbacks table
 * Represents feedback given to a creation
 */
@Entity
@Table(name = "feedbacks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Feedback {
    
    // Primary key with auto increment
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    // Foreign key to creations table
    // Many feedbacks belong to one creation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creation_id", nullable = false)
    private Creation creation;
    
    // Type of feedback: ROASTING or TOSTING
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeedbackType type;
    
    // Feel level intensity (1-5 or similar scale)
    @Column(name = "feel_level", nullable = false)
    private Integer feelLevel;
    
    // The actual feedback content - required field
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    // Name of the feedback author - required field
    @Column(name = "author_name", nullable = false, length = 50)
    private String authorName;
    
    // IP address of the author - required field for tracking
    @Column(name = "ip_address", nullable = false, length = 50)
    private String ipAddress;
    
    // Client token for session tracking - required field
    @Column(name = "client_token", nullable = false, length = 50)
    private String clientToken;
    
    // Timestamp when feedback was created
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}

