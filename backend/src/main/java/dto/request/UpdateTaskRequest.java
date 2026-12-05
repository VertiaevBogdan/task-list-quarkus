package dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Тело запроса на частичное обновление задачи ({@code PATCH /api/tasks/{id}}).
 *
 * <p>Все поля необязательны. Правило: {@code null} или отсутствующее поле означает
 * «не менять». Как следствие, через этот запрос нельзя очистить поле
 * (например, убрать {@code dueDate}).
 *
 * @param title   новый заголовок; не длиннее 100 символов
 * @param text    новый текст; если передан, не может быть пустым
 * @param dueDate новый срок выполнения; если передан, не может быть в прошлом
 */
public record UpdateTaskRequest(
        @Size(max = 100)
        String title,
        @Size(min = 1)
        String text,
        @FutureOrPresent
        LocalDate dueDate
) {}
