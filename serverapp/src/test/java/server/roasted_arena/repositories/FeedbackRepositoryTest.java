// package server.roasted_arena.repositories;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
// import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
// import server.roasted_arena.models.Creation;
// import server.roasted_arena.models.Feedback;
// import server.roasted_arena.models.FeedbackType;

// import static org.assertj.core.api.Assertions.assertThat;

// /**
//  * Unit tests for FeedbackRepository
//  * Uses @DataJpaTest for testing repository layer with H2 in-memory database
//  */
// @DataJpaTest
// @DisplayName("FeedbackRepository Tests")
// class FeedbackRepositoryTest {

//     @Autowired
//     private TestEntityManager entityManager;

//     @Autowired
//     private FeedbackRepository feedbackRepository;

//     // Test data
//     private Creation creation1;
//     private Creation creation2;
//     private Feedback roasting1;
//     private Feedback roasting2;
//     private Feedback tosting1;
//     private Feedback tosting2;

//     /**
//      * Setup test data before each test
//      * Creates 2 creations with multiple feedbacks
//      */
//     @BeforeEach
//     void setUp() {
//         creation1 = new Creation();
//         creation1.setOwnerName("John Doe");
//         creation1.setTitle("My Web Design");
//         creation1.setDescription("A beautiful website design");
//         entityManager.persist(creation1);

//         creation2 = new Creation();
//         creation2.setOwnerName("Jane Smith");
//         creation2.setTitle("Mobile App");
//         creation2.setDescription("An innovative mobile application");
//         entityManager.persist(creation2);

//         roasting1 = new Feedback();
//         roasting1.setCreation(creation1);
//         roasting1.setType(FeedbackType.ROASTING);
//         roasting1.setFeelLevel(3);
//         roasting1.setContent("The color scheme needs improvement");
//         roasting1.setAuthorName("Critic 1");
//         roasting1.setIpAddress("192.168.1.1");
//         roasting1.setClientToken("token1");
//         entityManager.persist(roasting1);

//         roasting2 = new Feedback();
//         roasting2.setCreation(creation1);
//         roasting2.setType(FeedbackType.ROASTING);
//         roasting2.setFeelLevel(5);
//         roasting2.setContent("Navigation is very confusing");
//         roasting2.setAuthorName("Critic 2");
//         roasting2.setIpAddress("192.168.1.2");
//         roasting2.setClientToken("token2");
//         entityManager.persist(roasting2);

//         tosting1 = new Feedback();
//         tosting1.setCreation(creation1);
//         tosting1.setType(FeedbackType.TOSTING);
//         tosting1.setFeelLevel(4);
//         tosting1.setContent("Great layout and design!");
//         tosting1.setAuthorName("Fan 1");
//         tosting1.setIpAddress("192.168.1.3");
//         tosting1.setClientToken("token3");
//         entityManager.persist(tosting1);

//         tosting2 = new Feedback();
//         tosting2.setCreation(creation1);
//         tosting2.setType(FeedbackType.TOSTING);
//         tosting2.setFeelLevel(5);
//         tosting2.setContent("Absolutely amazing work!");
//         tosting2.setAuthorName("Fan 2");
//         tosting2.setIpAddress("192.168.1.4");
//         tosting2.setClientToken("token4");
//         entityManager.persist(tosting2);

//         entityManager.flush();
//         entityManager.clear();
//     }

//     @Test
//     @DisplayName("Should calculate average feel level for ROASTING type")
//     void testGetAverageFeelLevelByCreationAndType_Roasting() {
//         // When: Calculate average feel level for roasting feedbacks
//         // creation1 has 2 roasting feedbacks: level 3 and level 5
//         // Expected average: (3 + 5) / 2 = 4.0
//         Double average = feedbackRepository.getAverageFeelLevelByCreationAndType(
//                 creation1.getId(),
//                 FeedbackType.ROASTING
//         );

//         // Then: Should return 4.0
//         assertThat(average).isNotNull();
//         assertThat(average).isEqualTo(4.0);
//     }

//     @Test
//     @DisplayName("Should calculate average feel level for TOSTING type")
//     void testGetAverageFeelLevelByCreationAndType_Tosting() {
//         // When: Calculate average feel level for tosting feedbacks
//         // creation1 has 2 tosting feedbacks: level 4 and level 5
//         // Expected average: (4 + 5) / 2 = 4.5
//         Double average = feedbackRepository.getAverageFeelLevelByCreationAndType(
//                 creation1.getId(),
//                 FeedbackType.TOSTING
//         );

//         // Then: Should return 4.5
//         assertThat(average).isNotNull();
//         assertThat(average).isEqualTo(4.5);
//     }

//     @Test
//     @DisplayName("Should return null when calculating average for creation with no feedbacks of specified type")
//     void testGetAverageFeelLevelByCreationAndType_NoFeedbacks() {
//         Double average = feedbackRepository.getAverageFeelLevelByCreationAndType(
//                 creation2.getId(),
//                 FeedbackType.ROASTING
//         );

//         assertThat(average).isNull();
//     }

//     @Test
//     @DisplayName("Should save and retrieve feedback with all fields correctly")
//     @SuppressWarnings("null")
//     void testSaveAndRetrieveFeedback() {
//         Feedback newFeedback = new Feedback();
//         newFeedback.setCreation(creation2);
//         newFeedback.setType(FeedbackType.ROASTING);
//         newFeedback.setFeelLevel(3);
//         newFeedback.setContent("Test feedback content");
//         newFeedback.setAuthorName("Test Author");
//         newFeedback.setIpAddress("10.0.0.1");
//         newFeedback.setClientToken("test-token");

//         Feedback saved = feedbackRepository.save(newFeedback);
//         entityManager.flush();
//         entityManager.clear();

//         Integer savedId = saved.getId();
//         assertThat(savedId).isNotNull();
        
//         Feedback retrieved = feedbackRepository.findById(savedId).orElse(null);
//         assertThat(retrieved).isNotNull();
//         assertThat(retrieved.getType()).isEqualTo(FeedbackType.ROASTING);
//         assertThat(retrieved.getFeelLevel()).isEqualTo(3);
//         assertThat(retrieved.getContent()).isEqualTo("Test feedback content");
//         assertThat(retrieved.getAuthorName()).isEqualTo("Test Author");
//         assertThat(retrieved.getIpAddress()).isEqualTo("10.0.0.1");
//         assertThat(retrieved.getClientToken()).isEqualTo("test-token");
//         assertThat(retrieved.getCreatedAt()).isNotNull();
//     }
// }

