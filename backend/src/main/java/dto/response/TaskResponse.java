package dto.response;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Представление задачи, которое API возвращает клиенту.
 *
 * @param id        идентификатор задачи
 * @param title     заголовок; может быть {@code null}
 * @param text      текст задачи
 * @param status    {@code true}, если задача выполнена
 * @param createdAt момент создания (UTC), в JSON сериализуется в ISO-8601
 * @param dueDate   срок выполнения в формате {@code yyyy-MM-dd}; может быть {@code null}
 */
public record TaskResponse(
    Long id,
    String title,
    String text,
    boolean status,
    Instant createdAt,
    LocalDate dueDate
) {}
