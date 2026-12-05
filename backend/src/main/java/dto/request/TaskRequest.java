package dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Тело запроса на создание задачи ({@code POST /api/tasks}).
 *
 * <p>Ограничения проверяются Bean Validation только если параметр ресурса
 * помечен {@code @Valid}; при нарушении клиент получает 400.
 *
 * @param title   заголовок задачи; необязателен, не длиннее 100 символов
 * @param text    текст задачи; обязателен и не может состоять только из пробелов
 * @param dueDate срок выполнения; необязателен, не может быть в прошлом
 *                (сравнивается с текущей датой в часовом поясе сервера).
 *                Это правило ввода: на уже сохранённую задачу оно не распространяется
 */
public record TaskRequest(
        @Size(max = 100)
        String title,
        @NotBlank
        String text,
        @FutureOrPresent
        LocalDate dueDate
) {}
