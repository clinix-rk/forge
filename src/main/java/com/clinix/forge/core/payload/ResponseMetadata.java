package com.clinix.forge.core.payload;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ResponseMetadata(
        Instant timestamp,
        PaginationMetadata pagination
) {

    public static ResponseMetadata create() {
        return new ResponseMetadata(Instant.now(), null);
    }

    public static ResponseMetadata paginated(
            PaginationMetadata pagination
    ) {
        return new ResponseMetadata(Instant.now(), pagination);
    }
}
