package dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @Size(max = 100)
        String title,
        @NotBlank
        String text
) {}
