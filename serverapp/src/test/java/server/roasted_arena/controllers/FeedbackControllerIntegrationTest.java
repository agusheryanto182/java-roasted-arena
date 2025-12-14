package server.roasted_arena.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import server.roasted_arena.dto.CreateFeedbackRequest;
import server.roasted_arena.models.Creation;
import server.roasted_arena.models.Feedback;
import server.roasted_arena.models.FeedbackType;
import server.roasted_arena.repositories.CreationRepository;
import server.roasted_arena.repositories.FeedbackRepository;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for FeedbackController
 * Tests full HTTP request/response cycle
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("FeedbackController Integration Tests")
@SuppressWarnings("null")
class FeedbackControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CreationRepository creationRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    private Creation testCreation;

    @BeforeEach
    void setUp() {
        // Clean up
        feedbackRepository.deleteAll();
        creationRepository.deleteAll();

        // Create test creation
        testCreation = new Creation();
        testCreation.setOwnerName("John Doe");
        testCreation.setTitle("Test Creation");
        testCreation.setDescription("Test Description");
        testCreation = creationRepository.save(testCreation);
    }

    @Test
    @DisplayName("POST /api/creations/{id}/feedbacks - Should create feedback successfully")
    void testCreateFeedback_Success() throws Exception {
        // Given
        CreateFeedbackRequest request = CreateFeedbackRequest.builder()
                .type(FeedbackType.ROASTING)
                .feelLevel(4)
                .content("Great work but needs some improvement in color scheme")
                .authorName("Jane Smith")
                .build();

        // When & Then
        mockMvc.perform(post("/api/creations/{id}/feedbacks", testCreation.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.type").value("ROASTING"))
                .andExpect(jsonPath("$.feelLevel").value(4))
                .andExpect(jsonPath("$.content").value("Great work but needs some improvement in color scheme"))
                .andExpect(jsonPath("$.authorName").value("Jane Smith"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @DisplayName("POST /api/creations/{id}/feedbacks - Should return 400 for validation errors")
    void testCreateFeedback_ValidationError() throws Exception {
        // Given - Invalid request (missing required fields)
        CreateFeedbackRequest request = CreateFeedbackRequest.builder()
                .type(FeedbackType.ROASTING)
                // Missing feelLevel, content, authorName
                .build();

        // When & Then
        mockMvc.perform(post("/api/creations/{id}/feedbacks", testCreation.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/creations/{id}/feedbacks - Should return 400 for invalid feelLevel")
    void testCreateFeedback_InvalidFeelLevel() throws Exception {
        // Given - feelLevel out of range (1-5)
        CreateFeedbackRequest request = CreateFeedbackRequest.builder()
                .type(FeedbackType.ROASTING)
                .feelLevel(10) // Invalid: must be 1-5
                .content("Test content with more than ten characters")
                .authorName("Test Author")
                .build();

        // When & Then
        mockMvc.perform(post("/api/creations/{id}/feedbacks", testCreation.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/creations/{id}/feedbacks - Should return 404 for non-existent creation")
    void testCreateFeedback_CreationNotFound() throws Exception {
        // Given
        CreateFeedbackRequest request = CreateFeedbackRequest.builder()
                .type(FeedbackType.ROASTING)
                .feelLevel(4)
                .content("Great work but needs improvement")
                .authorName("Jane Smith")
                .build();

        // When & Then
        mockMvc.perform(post("/api/creations/{id}/feedbacks", 99999)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/creations/{id}/feedbacks - Should get all feedbacks for creation")
    void testGetFeedbacksByCreation_All() throws Exception {
        // Given - Create some feedbacks
        createTestFeedback(FeedbackType.ROASTING, 3, "Needs work");
        createTestFeedback(FeedbackType.TOSTING, 5, "Amazing!");

        // When & Then
        mockMvc.perform(get("/api/creations/{id}/feedbacks", testCreation.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type").exists())
                .andExpect(jsonPath("$[1].type").exists());
    }

    @Test
    @DisplayName("GET /api/creations/{id}/feedbacks - Should filter by type ROASTING")
    void testGetFeedbacksByCreation_FilterRoasting() throws Exception {
        // Given
        createTestFeedback(FeedbackType.ROASTING, 3, "Needs work");
        createTestFeedback(FeedbackType.ROASTING, 4, "Could be better");
        createTestFeedback(FeedbackType.TOSTING, 5, "Amazing!");

        // When & Then
        mockMvc.perform(get("/api/creations/{id}/feedbacks", testCreation.getId())
                .param("type", "ROASTING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type").value("ROASTING"))
                .andExpect(jsonPath("$[1].type").value("ROASTING"));
    }

    @Test
    @DisplayName("GET /api/creations/{id}/feedbacks - Should filter by type TOSTING")
    void testGetFeedbacksByCreation_FilterTosting() throws Exception {
        // Given
        createTestFeedback(FeedbackType.ROASTING, 3, "Needs work");
        createTestFeedback(FeedbackType.TOSTING, 5, "Amazing!");
        createTestFeedback(FeedbackType.TOSTING, 4, "Very good!");

        // When & Then
        mockMvc.perform(get("/api/creations/{id}/feedbacks", testCreation.getId())
                .param("type", "TOSTING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type").value("TOSTING"))
                .andExpect(jsonPath("$[1].type").value("TOSTING"));
    }

    @Test
    @DisplayName("GET /api/creations/{id}/feedbacks - Should sort by createdAt DESC")
    void testGetFeedbacksByCreation_SortDesc() throws Exception {
        // Given
        createTestFeedback(FeedbackType.ROASTING, 3, "First");
        Thread.sleep(10); // Small delay to ensure different timestamps
        createTestFeedback(FeedbackType.ROASTING, 4, "Second");

        // When & Then
        mockMvc.perform(get("/api/creations/{id}/feedbacks", testCreation.getId())
                .param("sortField", "createdAt")
                .param("direction", "DESC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].content").value("Second")) // Newest first
                .andExpect(jsonPath("$[1].content").value("First"));
    }

    @Test
    @DisplayName("GET /api/creations/{id}/feedbacks - Should sort by createdAt ASC")
    void testGetFeedbacksByCreation_SortAsc() throws Exception {
        // Given
        createTestFeedback(FeedbackType.ROASTING, 3, "First");
        Thread.sleep(10);
        createTestFeedback(FeedbackType.ROASTING, 4, "Second");

        // When & Then
        mockMvc.perform(get("/api/creations/{id}/feedbacks", testCreation.getId())
                .param("sortField", "createdAt")
                .param("direction", "ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].content").value("First")) // Oldest first
                .andExpect(jsonPath("$[1].content").value("Second"));
    }

    @Test
    @DisplayName("GET /api/creations/{id}/feedbacks - Should return empty list for creation with no feedbacks")
    void testGetFeedbacksByCreation_EmptyList() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/creations/{id}/feedbacks", testCreation.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/creations/{id}/feedbacks - Should return 404 for non-existent creation")
    void testGetFeedbacksByCreation_CreationNotFound() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/creations/{id}/feedbacks", 99999))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/feedbacks/{id} - Should get feedback detail by ID")
    void testGetFeedbackById_Success() throws Exception {
        // Given
        Feedback feedback = createTestFeedback(FeedbackType.ROASTING, 4, "Great work!");

        // When & Then
        mockMvc.perform(get("/api/feedbacks/{id}", feedback.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(feedback.getId()))
                .andExpect(jsonPath("$.creationId").value(testCreation.getId()))
                .andExpect(jsonPath("$.type").value("ROASTING"))
                .andExpect(jsonPath("$.feelLevel").value(4))
                .andExpect(jsonPath("$.content").value("Great work!"))
                .andExpect(jsonPath("$.authorName").exists())
                .andExpect(jsonPath("$.ipAddress").exists()) 
                .andExpect(jsonPath("$.clientToken").exists()) 
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @DisplayName("GET /api/feedbacks/{id} - Should return 404 for non-existent feedback")
    void testGetFeedbackById_NotFound() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/feedbacks/{id}", 99999))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/creations/{id}/feedbacks - Should capture IP address")
    void testCreateFeedback_CaptureIpAddress() throws Exception {
        // Given
        CreateFeedbackRequest request = CreateFeedbackRequest.builder()
                .type(FeedbackType.ROASTING)
                .feelLevel(4)
                .content("Test feedback with IP capture")
                .authorName("Test Author")
                .build();

        // When
        String responseBody = mockMvc.perform(post("/api/creations/{id}/feedbacks", testCreation.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("X-Forwarded-For", "203.0.113.195"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Integer feedbackId = objectMapper.readTree(responseBody).get("id").asInt();
        
        mockMvc.perform(get("/api/feedbacks/{id}", feedbackId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ipAddress").value("203.0.113.195"));
    }

    @Test
    @DisplayName("POST /api/creations/{id}/feedbacks - Should generate client token")
    void testCreateFeedback_GenerateToken() throws Exception {
        // Given
        CreateFeedbackRequest request = CreateFeedbackRequest.builder()
                .type(FeedbackType.TOSTING)
                .feelLevel(5)
                .content("Excellent work with auto token generation!")
                .authorName("Happy User")
                .build();

        // When
        String responseBody = mockMvc.perform(post("/api/creations/{id}/feedbacks", testCreation.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Then
        Integer feedbackId = objectMapper.readTree(responseBody).get("id").asInt();
        
        // Verify token was generated
        mockMvc.perform(get("/api/feedbacks/{id}", feedbackId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientToken").exists())
                .andExpect(jsonPath("$.clientToken").isNotEmpty());
    }

    /**
     * Helper method to create test feedback
     */
    private Feedback createTestFeedback(FeedbackType type, int feelLevel, String content) {
        Feedback feedback = new Feedback();
        feedback.setCreation(testCreation);
        feedback.setType(type);
        feedback.setFeelLevel(feelLevel);
        feedback.setContent(content);
        feedback.setAuthorName("Test Author");
        feedback.setIpAddress("192.168.1.100");
        feedback.setClientToken("test-token");
        return feedbackRepository.save(feedback);
    }
}

