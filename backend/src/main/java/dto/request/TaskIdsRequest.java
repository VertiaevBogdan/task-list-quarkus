package dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Тело запроса для массовых операций над задачами
 * ({@code DELETE /api/tasks}, {@code PATCH /api/tasks}).
 *
 * <p>Пример JSON: {@code {"taskIds": [1, 2, 3]}}.
 *
 * @param taskIds идентификаторы задач; не {@code null}, может быть пустым.
 *                Идентификаторы несуществующих задач игнорируются
 */
public record TaskIdsRequest(@NotNull List<Long> taskIds) {}
