package server.roasted_arena.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import server.roasted_arena.models.Creation;
import server.roasted_arena.models.FeedbackType;

import java.util.List;
import java.util.Optional;

public interface CreationRepository extends JpaRepository<Creation, Integer> {

    List<Creation> findAllByOrderByCreatedAtDesc();

    List<Creation> findByOwnerNameContainingIgnoreCase(String ownerName);

    List<Creation> findByTitleContainingIgnoreCase(String title);

    @Query("SELECT c FROM Creation c LEFT JOIN FETCH c.feedbacks WHERE c.id = :id")
    Optional<Creation> findByIdWithFeedbacks(@Param("id") Integer id);
    
    /**
     * Find all creations with feedback count (for sorting by feedback count)
     */
    @Query("SELECT DISTINCT c FROM Creation c LEFT JOIN c.feedbacks f " +
           "GROUP BY c.id " +
           "ORDER BY COUNT(f.id) DESC, c.createdAt DESC")
    Page<Creation> findAllOrderByFeedbackCountDesc(Pageable pageable);
    
    /**
     * Find all creations sorted by roasting count
     */
    @Query("SELECT DISTINCT c FROM Creation c LEFT JOIN c.feedbacks f " +
           "WHERE f.type = :type OR f.type IS NULL " +
           "GROUP BY c.id " +
           "ORDER BY COUNT(CASE WHEN f.type = :type THEN 1 END) DESC, c.createdAt DESC")
    Page<Creation> findAllOrderByFeedbackTypeCountDesc(@Param("type") FeedbackType type, Pageable pageable);
}