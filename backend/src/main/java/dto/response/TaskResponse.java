package dto.response;

import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(
    Long id,
    String title,
    String text,
    boolean status,
    Instant createdAt,
    LocalDate dueDate
) {}
