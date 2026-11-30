package dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(
        @Size(max = 100)
        String title,
        @NotBlank
        String text,
        @FutureOrPresent
        LocalDate dueDate
) {}
