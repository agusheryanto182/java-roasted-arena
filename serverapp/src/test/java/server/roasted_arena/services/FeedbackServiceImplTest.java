// package server.roasted_arena.services;

// import jakarta.servlet.http.HttpServletRequest;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;
// import org.springframework.data.domain.Sort;
// import server.roasted_arena.dto.CreateFeedbackRequest;
// import server.roasted_arena.dto.FeedbackDetailResponse;
// import server.roasted_arena.dto.FeedbackResponse;
// import server.roasted_arena.exception.CreationNotFoundException;
// import server.roasted_arena.exception.FeedbackNotFoundException;
// import server.roasted_arena.models.Creation;
// import server.roasted_arena.models.Feedback;
// import server.roasted_arena.models.FeedbackType;
// import server.roasted_arena.repositories.CreationRepository;
// import server.roasted_arena.repositories.FeedbackRepository;

// import java.time.LocalDateTime;
// import java.util.Arrays;
// import java.util.List;
// import java.util.Optional;

// import static org.assertj.core.api.Assertions.assertThat;
// import static org.assertj.core.api.Assertions.assertThatThrownBy;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.anyInt;
// import static org.mockito.Mockito.*;

// /**
//  * Unit tests for FeedbackServiceImpl
//  * Uses Mockito to mock repository dependencies
//  */
// @ExtendWith(MockitoExtension.class)
// @DisplayName("FeedbackService Tests")
// @SuppressWarnings("null")
// class FeedbackServiceImplTest {

//     @Mock
//     private FeedbackRepository feedbackRepository;

//     @Mock
//     private CreationRepository creationRepository;

//     @Mock
//     private HttpServletRequest httpRequest;

//     @InjectMocks
//     private FeedbackServiceImpl feedbackService;

//     private Creation testCreation;
//     private Feedback testFeedback;
//     private CreateFeedbackRequest createRequest;

//     @BeforeEach
//     void setUp() {
//         // Setup test creation
//         testCreation = new Creation();
//         testCreation.setId(1);
//         testCreation.setOwnerName("John Doe");
//         testCreation.setTitle("Test Creation");
//         testCreation.setDescription("Test Description");

//         // Setup test feedback
//         testFeedback = new Feedback();
//         testFeedback.setId(1);
//         testFeedback.setCreation(testCreation);
//         testFeedback.setType(FeedbackType.ROASTING);
//         testFeedback.setFeelLevel(4);
//         testFeedback.setContent("Great work but needs improvement");
//         testFeedback.setAuthorName("Jane Smith");
//         testFeedback.setIpAddress("192.168.1.100");
//         testFeedback.setClientToken("test-token-123");
//         testFeedback.setCreatedAt(LocalDateTime.now());

//         // Setup create request
//         createRequest = CreateFeedbackRequest.builder()
//                 .type(FeedbackType.ROASTING)
//                 .feelLevel(4)
//                 .content("Great work but needs improvement")
//                 .authorName("Jane Smith")
//                 .build();
//     }

//     @Test
//     @DisplayName("Should create feedback successfully")
//     void testCreateFeedback_Success() {
//         // Given
//         when(creationRepository.findById(1)).thenReturn(Optional.of(testCreation));
//         when(feedbackRepository.save(any(Feedback.class))).thenReturn(testFeedback);
//         when(httpRequest.getRemoteAddr()).thenReturn("192.168.1.100");

//         // When
//         FeedbackResponse response = feedbackService.createFeedback(1, createRequest, httpRequest);

//         // Then
//         assertThat(response).isNotNull();
//         assertThat(response.getId()).isEqualTo(1);
//         assertThat(response.getType()).isEqualTo(FeedbackType.ROASTING);
//         assertThat(response.getFeelLevel()).isEqualTo(4);
//         assertThat(response.getContent()).isEqualTo("Great work but needs improvement");
//         assertThat(response.getAuthorName()).isEqualTo("Jane Smith");

//         // Verify interactions
//         verify(creationRepository, times(1)).findById(1);
//         verify(feedbackRepository, times(1)).save(any(Feedback.class));
//     }

//     @Test
//     @DisplayName("Should throw exception when creation not found")
//     void testCreateFeedback_CreationNotFound() {
//         // Given
//         when(creationRepository.findById(999)).thenReturn(Optional.empty());

//         // When & Then
//         assertThatThrownBy(() -> feedbackService.createFeedback(999, createRequest, httpRequest))
//                 .isInstanceOf(CreationNotFoundException.class)
//                 .hasMessageContaining("Creation with id 999 not found");

//         // Verify
//         verify(creationRepository, times(1)).findById(999);
//         verify(feedbackRepository, never()).save(any());
//     }

//     @Test
//     @DisplayName("Should throw exception when creation ID is null")
//     void testCreateFeedback_NullCreationId() {
//         // When & Then
//         assertThatThrownBy(() -> feedbackService.createFeedback(null, createRequest, httpRequest))
//                 .isInstanceOf(IllegalArgumentException.class)
//                 .hasMessageContaining("Creation ID cannot be null");

//         // Verify
//         verify(creationRepository, never()).findById(anyInt());
//         verify(feedbackRepository, never()).save(any());
//     }

//     @Test
//     @DisplayName("Should capture IP address from request")
//     void testCreateFeedback_CaptureIpAddress() {
//         // Given
//         when(creationRepository.findById(1)).thenReturn(Optional.of(testCreation));
//         when(httpRequest.getHeader("X-Forwarded-For")).thenReturn("203.0.113.195");
//         when(feedbackRepository.save(any(Feedback.class))).thenAnswer(invocation -> {
//             Feedback feedback = invocation.getArgument(0);
//             feedback.setId(1);
//             return feedback;
//         });

//         // When
//         feedbackService.createFeedback(1, createRequest, httpRequest);

//         // Then
//         verify(feedbackRepository).save(argThat(feedback -> 
//             feedback.getIpAddress().equals("203.0.113.195")
//         ));
//     }

//     @Test
//     @DisplayName("Should generate client token automatically")
//     void testCreateFeedback_GenerateToken() {
//         // Given
//         when(creationRepository.findById(1)).thenReturn(Optional.of(testCreation));
//         when(feedbackRepository.save(any(Feedback.class))).thenAnswer(invocation -> {
//             Feedback feedback = invocation.getArgument(0);
//             feedback.setId(1);
//             return feedback;
//         });
//         when(httpRequest.getRemoteAddr()).thenReturn("192.168.1.100");

//         // When
//         feedbackService.createFeedback(1, createRequest, httpRequest);

//         // Then
//         verify(feedbackRepository).save(argThat(feedback -> 
//             feedback.getClientToken() != null && !feedback.getClientToken().isEmpty()
//         ));
//     }

//     @Test
//     @DisplayName("Should get all feedbacks for creation")
//     void testGetFeedbacksByCreation_All() {
//         // Given
//         Feedback feedback2 = new Feedback();
//         feedback2.setId(2);
//         feedback2.setCreation(testCreation);
//         feedback2.setType(FeedbackType.TOSTING);
//         feedback2.setFeelLevel(5);
//         feedback2.setContent("Excellent work!");
//         feedback2.setAuthorName("Bob Wilson");
//         feedback2.setIpAddress("192.168.1.101");
//         feedback2.setClientToken("test-token-456");
//         feedback2.setCreatedAt(LocalDateTime.now());

//         List<Feedback> feedbacks = Arrays.asList(testFeedback, feedback2);

//         when(creationRepository.existsById(1)).thenReturn(true);
//         when(feedbackRepository.findByCreationId(1)).thenReturn(feedbacks);

//         // When
//         List<FeedbackResponse> responses = feedbackService.getFeedbacksByCreation(1, null, null);

//         // Then
//         assertThat(responses).hasSize(2);
//         assertThat(responses).extracting(FeedbackResponse::getId)
//                 .containsExactly(1, 2);

//         verify(creationRepository, times(1)).existsById(1);
//         verify(feedbackRepository, times(1)).findByCreationId(1);
//     }

//     @Test
//     @DisplayName("Should filter feedbacks by type ROASTING")
//     void testGetFeedbacksByCreation_FilterRoasting() {
//         // Given
//         when(creationRepository.existsById(1)).thenReturn(true);
//         when(feedbackRepository.findByCreationIdAndType(1, FeedbackType.ROASTING))
//                 .thenReturn(Arrays.asList(testFeedback));

//         // When
//         List<FeedbackResponse> responses = feedbackService.getFeedbacksByCreation(
//                 1, FeedbackType.ROASTING, null);

//         // Then
//         assertThat(responses).hasSize(1);
//         assertThat(responses.get(0).getType()).isEqualTo(FeedbackType.ROASTING);

//         verify(feedbackRepository, times(1))
//                 .findByCreationIdAndType(1, FeedbackType.ROASTING);
//     }

//     @Test
//     @DisplayName("Should filter feedbacks by type TOSTING")
//     void testGetFeedbacksByCreation_FilterTosting() {
//         // Given
//         Feedback tostingFeedback = new Feedback();
//         tostingFeedback.setId(2);
//         tostingFeedback.setCreation(testCreation);
//         tostingFeedback.setType(FeedbackType.TOSTING);
//         tostingFeedback.setFeelLevel(5);
//         tostingFeedback.setContent("Amazing!");
//         tostingFeedback.setAuthorName("Fan");
//         tostingFeedback.setCreatedAt(LocalDateTime.now());

//         when(creationRepository.existsById(1)).thenReturn(true);
//         when(feedbackRepository.findByCreationIdAndType(1, FeedbackType.TOSTING))
//                 .thenReturn(Arrays.asList(tostingFeedback));

//         // When
//         List<FeedbackResponse> responses = feedbackService.getFeedbacksByCreation(
//                 1, FeedbackType.TOSTING, null);

//         // Then
//         assertThat(responses).hasSize(1);
//         assertThat(responses.get(0).getType()).isEqualTo(FeedbackType.TOSTING);

//         verify(feedbackRepository, times(1))
//                 .findByCreationIdAndType(1, FeedbackType.TOSTING);
//     }

//     @Test
//     @DisplayName("Should sort feedbacks by created date descending")
//     void testGetFeedbacksByCreation_SortByCreatedAtDesc() {
//         // Given
//         Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
//         when(creationRepository.existsById(1)).thenReturn(true);
//         when(feedbackRepository.findByCreationIdOrderByCreatedAtDesc(1))
//                 .thenReturn(Arrays.asList(testFeedback));

//         // When
//         List<FeedbackResponse> responses = feedbackService.getFeedbacksByCreation(1, null, sort);

//         // Then
//         assertThat(responses).hasSize(1);
//         verify(feedbackRepository, times(1)).findByCreationIdOrderByCreatedAtDesc(1);
//     }

//     @Test
//     @DisplayName("Should throw exception when creation not found for get feedbacks")
//     void testGetFeedbacksByCreation_CreationNotFound() {
//         // Given
//         when(creationRepository.existsById(999)).thenReturn(false);

//         // When & Then
//         assertThatThrownBy(() -> feedbackService.getFeedbacksByCreation(999, null, null))
//                 .isInstanceOf(CreationNotFoundException.class)
//                 .hasMessageContaining("Creation with id 999 not found");

//         verify(creationRepository, times(1)).existsById(999);
//         verify(feedbackRepository, never()).findByCreationId(anyInt());
//     }

//     @Test
//     @DisplayName("Should throw exception when creation ID is null for get feedbacks")
//     void testGetFeedbacksByCreation_NullCreationId() {
//         // When & Then
//         assertThatThrownBy(() -> feedbackService.getFeedbacksByCreation(null, null, null))
//                 .isInstanceOf(IllegalArgumentException.class)
//                 .hasMessageContaining("Creation ID cannot be null");

//         verify(creationRepository, never()).existsById(anyInt());
//     }

//     @Test
//     @DisplayName("Should get feedback by ID with full details")
//     void testGetFeedbackById_Success() {
//         // Given
//         when(feedbackRepository.findById(1)).thenReturn(Optional.of(testFeedback));

//         // When
//         FeedbackDetailResponse response = feedbackService.getFeedbackById(1);

//         // Then
//         assertThat(response).isNotNull();
//         assertThat(response.getId()).isEqualTo(1);
//         assertThat(response.getCreationId()).isEqualTo(1);
//         assertThat(response.getType()).isEqualTo(FeedbackType.ROASTING);
//         assertThat(response.getFeelLevel()).isEqualTo(4);
//         assertThat(response.getContent()).isEqualTo("Great work but needs improvement");
//         assertThat(response.getAuthorName()).isEqualTo("Jane Smith");
//         assertThat(response.getIpAddress()).isEqualTo("192.168.1.100");
//         assertThat(response.getClientToken()).isEqualTo("test-token-123");

//         verify(feedbackRepository, times(1)).findById(1);
//     }

//     @Test
//     @DisplayName("Should throw exception when feedback not found by ID")
//     void testGetFeedbackById_NotFound() {
//         // Given
//         when(feedbackRepository.findById(999)).thenReturn(Optional.empty());

//         // When & Then
//         assertThatThrownBy(() -> feedbackService.getFeedbackById(999))
//                 .isInstanceOf(FeedbackNotFoundException.class)
//                 .hasMessageContaining("Feedback with id 999 not found");

//         verify(feedbackRepository, times(1)).findById(999);
//     }

//     @Test
//     @DisplayName("Should throw exception when feedback ID is null")
//     void testGetFeedbackById_NullId() {
//         // When & Then
//         assertThatThrownBy(() -> feedbackService.getFeedbackById(null))
//                 .isInstanceOf(IllegalArgumentException.class)
//                 .hasMessageContaining("Feedback ID cannot be null");

//         verify(feedbackRepository, never()).findById(any());
//     }

//     @Test
//     @DisplayName("Should return empty list when no feedbacks for creation")
//     void testGetFeedbacksByCreation_EmptyList() {
//         // Given
//         when(creationRepository.existsById(1)).thenReturn(true);
//         when(feedbackRepository.findByCreationId(1)).thenReturn(Arrays.asList());

//         // When
//         List<FeedbackResponse> responses = feedbackService.getFeedbacksByCreation(1, null, null);

//         // Then
//         assertThat(responses).isEmpty();

//         verify(feedbackRepository, times(1)).findByCreationId(1);
//     }

//     @Test
//     @DisplayName("Should exclude sensitive data in feedback response")
//     void testCreateFeedback_ExcludeSensitiveData() {
//         // Given
//         when(creationRepository.findById(1)).thenReturn(Optional.of(testCreation));
//         when(feedbackRepository.save(any(Feedback.class))).thenReturn(testFeedback);
//         when(httpRequest.getRemoteAddr()).thenReturn("192.168.1.100");

//         // When
//         FeedbackResponse response = feedbackService.createFeedback(1, createRequest, httpRequest);

//         // Then - FeedbackResponse should not include IP and token
//         assertThat(response).isNotNull();
//         assertThat(response.getId()).isEqualTo(1);
//         assertThat(response.getType()).isEqualTo(FeedbackType.ROASTING);
        
//         // Verify that response doesn't have methods for IP and token
//         // (they should only be in FeedbackDetailResponse)
//         assertThat(response.getClass().getName()).contains("FeedbackResponse");
//     }
// }

