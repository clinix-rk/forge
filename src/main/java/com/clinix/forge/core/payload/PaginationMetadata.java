package com.clinix.forge.core.payload;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

public record PaginationMetadata(
        @Schema(
                description = "Zero-based index of the current page",
                example = "0",
                minimum = "0"
        )
        int page,

        @Schema(
                description = "Maximum number of elements per page",
                example = "20",
                minimum = "1"
        )
        int size,

        @Schema(
                description = "Total number of matching elements",
                example = "100",
                minimum = "0"
        )
        long totalElements,

        @Schema(
                description = "Total number of pages",
                example = "5",
                minimum = "0"
        )
        int totalPages,

        @Schema(
                description = "Whether another page exists after this page",
                example = "true"
        )
        boolean hasNext,

        @Schema(
                description = "Whether a page exists before this page",
                example = "false"
        )
        boolean hasPrevious
) {

    private static final String NEGATIVE_PAGE_INDEX = "pageIndex must not be negative";
    private static final String NON_POSITIVE_PAGE_SIZE = "pageSize must be positive";
    private static final String NEGATIVE_TOTAL_ELEMENTS = "totalElements must not be negative";
    private static final String NEGATIVE_TOTAL_PAGES = "totalPages must not be negative";
    private static final String INCONSISTENT_HAS_NEXT = "hasNext does not match pageIndex and totalPages";
    private static final String INCONSISTENT_HAS_PREVIOUS = "hasPrevious does not match pageIndex";

    public PaginationMetadata {
        if (page < 0) {
            throw new IllegalArgumentException(NEGATIVE_PAGE_INDEX);
        }

        if (size <= 0) {
            throw new IllegalArgumentException(NON_POSITIVE_PAGE_SIZE);
        }

        if (totalElements < 0) {
            throw new IllegalArgumentException(NEGATIVE_TOTAL_ELEMENTS);
        }

        if (totalPages < 0) {
            throw new IllegalArgumentException(NEGATIVE_TOTAL_PAGES);
        }

        if (hasNext != (page + 1 < totalPages)) {
            throw new IllegalArgumentException(INCONSISTENT_HAS_NEXT);
        }

        if (hasPrevious != (page > 0)) {
            throw new IllegalArgumentException(INCONSISTENT_HAS_PREVIOUS);
        }
    }

    public static PaginationMetadata of(Page<?> result) {
        int pageIndex = result.getNumber();
        int pageSize = result.getSize();
        long totalElements = result.getTotalElements();
        int totalPages = result.getTotalPages();
        boolean hasNext = result.hasNext();
        boolean hasPrevious = result.hasPrevious();

        return new PaginationMetadata(
                pageIndex,
                pageSize,
                totalElements,
                totalPages,
                hasNext,
                hasPrevious
        );
    }
}
