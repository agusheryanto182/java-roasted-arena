package server.roasted_arena.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import server.roasted_arena.models.Feedback;
import server.roasted_arena.models.FeedbackType;

/**
 * Repository interface for Feedback entity
 * Provides CRUD operations and custom queries for feedback management
 */
public interface FeedbackRepository extends JpaRepository<Feedback, Integer> {
    
    // Find all feedbacks for a specific creation
    Page<Feedback> findByCreationId(Integer creationId, Pageable pageable);

    // Find feedbacks by creation and type (ROASTING or TOSTING)
    Page<Feedback> findByCreationIdAndType(Integer creationId, FeedbackType type, Pageable pageable);

    /**
     * Calculate average feel level for a specific creation and feedback type
     * Returns null if no feedbacks found
     * 
     * @param creationId The ID of the creation
     * @param type The type of feedback (ROASTING or TOSTING)
     * @return Average feel level as Double, or null if no feedbacks
     */
    @Query("SELECT AVG(f.feelLevel) FROM Feedback f WHERE f.creation.id = :creationId AND f.type = :type")
    Double getAverageFeelLevelByCreationAndType(@Param("creationId") Integer creationId, @Param("type") FeedbackType type);
}