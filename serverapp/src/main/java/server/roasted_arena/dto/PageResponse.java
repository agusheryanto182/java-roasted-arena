package server.roasted_arena.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Paginated response wrapper")
public class PageResponse<T> {

    @Schema(description = "List of items in current page")
    private List<T> content;
    
    @Schema(description = "Current page number (0-indexed)", example = "0")
    private int page;
    
    @Schema(description = "Number of items per page", example = "10")
    private int size;
    
    @Schema(description = "Total number of items across all pages", example = "100")
    private long totalElements;
    
    @Schema(description = "Total number of pages", example = "10")
    private int totalPages;
    
    @Schema(description = "Whether this is the last page", example = "false")
    private boolean isLast;

    public static <T> PageResponse<T> fromPage(Page<?> pageObject, List<T> content) {
        return PageResponse.<T>builder()
                .content(content)
                .page(pageObject.getNumber())
                .size(pageObject.getSize())
                .totalElements(pageObject.getTotalElements())
                .totalPages(pageObject.getTotalPages())
                .isLast(pageObject.isLast())
                .build();
    }
}
