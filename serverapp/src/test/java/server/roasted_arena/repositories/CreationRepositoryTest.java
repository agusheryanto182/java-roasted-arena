package server.roasted_arena.repositories;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import server.roasted_arena.models.Creation;
import server.roasted_arena.models.Feedback;
import server.roasted_arena.models.FeedbackType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class CreationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CreationRepository creationRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    private Creation creation1;
    private Creation creation2;

    @BeforeEach
    void setUp() {
        creation1 = new Creation();
        creation1.setOwnerName("John Doe");
        creation1.setTitle("My First Project");
        creation1.setDescription("Description 1");
        creation1.setCreatedAt(LocalDateTime.now().minusDays(1));
        entityManager.persist(creation1);

        creation2.setOwnerName("Jane Smith");
        creation2.setTitle("My Second Project");
        creation2.setDescription("Description 2");
        creation2.setCreatedAt(LocalDateTime.now());
        entityManager.persist(creation2);

        entityManager.flush();
    }

    @Test
    void testFindAllByOrderByCreatedAtDesc() {
        List<Creation> creations = creationRepository.findAllByOrderByCreatedAtDesc();

        assertThat(creations).hasSize(2);
        assertThat(creations.get(0).getTitle()).isEqualTo("My Second Project");
        assertThat(creations.get(1).getTitle()).isEqualTo("My First Project");
    }

    @Test
    void testFindByOwnerNameContainingIgnoreCase() {
        List<Creation> creations = creationRepository.findByOwnerNameContainingIgnoreCase("john");
        assertThat(creations).hasSize(1);
        assertThat(creations.get(0).getOwnerName()).isEqualTo("John Doe");

        List<Creation> creations2 = creationRepository.findByOwnerNameContainingIgnoreCase("SMITH");
        assertThat(creations2).hasSize(1);
        assertThat(creations2.get(0).getOwnerName()).isEqualTo("Jane Smith");
    }

    @Test
    void testFindByTitleContainingIgnoreCase() {
        List<Creation> creations = creationRepository.findByTitleContainingIgnoreCase("project");
        assertThat(creations).hasSize(2);

        List<Creation> creations2 = creationRepository.findByTitleContainingIgnoreCase("fIrSt");
        assertThat(creations2).hasSize(1);
        assertThat(creations2.get(0).getTitle()).isEqualTo("My First Project");
    }

    @Test
    void testFindByIdWithFeedbacks_SolvesN1Problem() {
        Feedback feedback1 = new Feedback();
        feedback1.setType(FeedbackType.TOSTING);
        feedback1.setFeelLevel(5);
        feedback1.setContent("Bagus!");
        feedback1.setAuthorName("User1");
        feedback1.setIpAddress("127.0.0.1");
        feedback1.setClientToken("token123");

        creation1.addFeedback(feedback1);

        entityManager.persistAndFlush(creation1);

        entityManager.clear();

        Optional<Creation> found = creationRepository.findByIdWithFeedbacks(creation1.getId());

        assertThat(found).isPresent();
        Creation foundCreation = found.get();

        assertThat(foundCreation.getFeedbacks()).hasSize(1);
        assertThat(foundCreation.getFeedbacks().get(0).getContent()).isEqualTo("Bagus!");
    }

    @Test
    void testCascadeOperations_DeleteCreationDeletesFeedbacks() {
        Feedback feedback1 = new Feedback();
        feedback1.setType(FeedbackType.ROASTING);
        feedback1.setFeelLevel(1);
        feedback1.setContent("Jelek!");
        feedback1.setAuthorName("User2");
        feedback1.setIpAddress("127.0.0.2");
        feedback1.setClientToken("token456");

        creation1.addFeedback(feedback1);

        entityManager.persistAndFlush(creation1);

        Integer creationId = creation1.getId();
        Integer feedbackId = feedback1.getId();

        assertThat(creationRepository.findById(creationId)).isPresent();
        assertThat(feedbackRepository.findById(feedbackId)).isPresent();

        creationRepository.deleteById(creationId);
        entityManager.flush();
        entityManager.clear();

        assertThat(creationRepository.findById(creationId)).isNotPresent();
        assertThat(feedbackRepository.findById(feedbackId)).isNotPresent();
    }
}