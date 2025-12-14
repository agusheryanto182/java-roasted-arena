package server.roasted_arena.services;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import server.roasted_arena.dto.CreateFeedbackRequest;
import server.roasted_arena.dto.FeedbackResponse;
import server.roasted_arena.dto.PageResponse;
import server.roasted_arena.exception.CreationNotFoundException;
import server.roasted_arena.models.Creation;
import server.roasted_arena.models.Feedback;
import server.roasted_arena.models.FeedbackType;
import server.roasted_arena.repositories.CreationRepository;
import server.roasted_arena.repositories.FeedbackRepository;
import server.roasted_arena.utils.IpAddressUtil;
import server.roasted_arena.utils.TokenUtil;

import java.util.List;

/**
 * Implementation of FeedbackService
 * Handles all business logic for feedback operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final CreationRepository creationRepository;

    /**
     * Create new feedback for a creation
     * Automatically captures IP address and generates client token from request
     */
    @Override
    @Transactional
    public FeedbackResponse createFeedback(Integer creationId, CreateFeedbackRequest request, HttpServletRequest httpRequest) {
        if (creationId == null) {
            throw new IllegalArgumentException("Creation ID cannot be null");
        }

        Creation creation = creationRepository.findById(creationId)
                .orElseThrow(() -> new CreationNotFoundException("Creation with id " + creationId + " not found"));

        String ipAddress = IpAddressUtil.getClientIpAddress(httpRequest);

        String clientToken = TokenUtil.generateClientToken();

        Feedback feedback = new Feedback();
        feedback.setCreation(creation);
        feedback.setType(request.getType());
        feedback.setFeelLevel(request.getFeelLevel());
        feedback.setContent(request.getContent());
        feedback.setAuthorName(request.getAuthorName());
        feedback.setIpAddress(ipAddress);
        feedback.setClientToken(clientToken);

        Feedback savedFeedback = feedbackRepository.save(feedback);

        return FeedbackResponse.fromEntity(savedFeedback);
    }

    /**
     * Get feedbacks for a creation with optional filtering and sorting
     */
    @Override
    public PageResponse<FeedbackResponse> getFeedbacksByCreation(Integer creationId, FeedbackType type, Pageable pageable) {
        if (creationId == null) {
            throw new IllegalArgumentException("Creation ID cannot be null");
        }

        if (!creationRepository.existsById(creationId)) {
            throw new CreationNotFoundException("Creation with id " + creationId + " not found");
        }

        Page<Feedback> feedbacksPage;

        if (type != null) {
            feedbacksPage = feedbackRepository.findByCreationIdAndType(creationId, type, pageable);
         } else {
            feedbacksPage = feedbackRepository.findByCreationId(creationId, pageable);
         }

        List<FeedbackResponse> dtoList = feedbacksPage.getContent().stream()
                .map(FeedbackResponse::fromEntity)
                .toList();

        return PageResponse.fromPage(feedbacksPage, dtoList);
    }
}

