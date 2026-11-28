package dto.response;

import java.time.Instant;

public record TaskResponse(
    Long id,
    String title,
    String text,
    boolean status,
    Instant createdAt
) {}
