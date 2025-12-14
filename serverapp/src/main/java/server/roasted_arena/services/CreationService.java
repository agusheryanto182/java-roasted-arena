package server.roasted_arena.services;

import org.springframework.data.domain.Pageable;
import server.roasted_arena.dto.CreateCreationRequest;
import server.roasted_arena.dto.CreationDetailResponse;
import server.roasted_arena.dto.CreationResponse;
import server.roasted_arena.dto.PageResponse;

public interface CreationService {

    CreationResponse createCreation(CreateCreationRequest request);

    PageResponse<CreationResponse> getAllCreations(Pageable pageable);

    CreationDetailResponse getCreationById(Integer id);
}
