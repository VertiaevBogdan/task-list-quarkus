package dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record TaskIdsRequest(@Valid @NotNull List<Long> taskIds) {}
