package server.roasted_arena.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import server.roasted_arena.dto.CreateCreationRequest;
import server.roasted_arena.dto.CreationDetailResponse;
import server.roasted_arena.dto.CreationResponse;
import server.roasted_arena.dto.PageResponse;
import server.roasted_arena.exception.CreationNotFoundException;
import server.roasted_arena.models.Creation;
import server.roasted_arena.models.FeedbackType;
import server.roasted_arena.repositories.CreationRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreationServiceImpl implements CreationService {

    private final CreationRepository creationRepository;

    @Override
    @Transactional
    public CreationResponse createCreation(CreateCreationRequest request) {
        Creation creation = request.toEntity();

        Creation savedCreation = creationRepository.save(creation);
        log.info("New creation saved with id: {}", savedCreation.getId());

        return CreationResponse.fromEntity(savedCreation);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CreationResponse> getAllCreations(Pageable pageable) {
        Page<Creation> creationPage;
        
        String sortField = pageable.getSort().stream()
                .findFirst()
                .map(Sort.Order::getProperty)
                .orElse("");
        
        if ("feedbackCount".equals(sortField)) {
            PageRequest pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
            creationPage = creationRepository.findAllOrderByFeedbackCountDesc(pageRequest);
        } else if ("roastingCount".equals(sortField)) {
            PageRequest pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
            creationPage = creationRepository.findAllOrderByFeedbackTypeCountDesc(FeedbackType.ROASTING, pageRequest);
        } else if ("tostingCount".equals(sortField)) {
            PageRequest pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
            creationPage = creationRepository.findAllOrderByFeedbackTypeCountDesc(FeedbackType.TOSTING, pageRequest);
        } else {
            creationPage = creationRepository.findAll(pageable);
        }

        List<CreationResponse> dtoList = creationPage.getContent().stream()
                .map(CreationResponse::fromEntity)
                .toList();

        return PageResponse.fromPage(creationPage, dtoList);
    }

    @Override
    @Transactional(readOnly = true)
    public CreationDetailResponse getCreationById(Integer id) {
        Creation creation = creationRepository.findByIdWithFeedbacks(id)
                .orElseThrow(() -> {
                    log.warn("Failed to find creation with id: {}", id);
                    return new CreationNotFoundException("Creation not found with id: " + id);
                });

        log.info("Fetched creation details for id: {}", id);

        return CreationDetailResponse.fromEntity(creation);
    }
}