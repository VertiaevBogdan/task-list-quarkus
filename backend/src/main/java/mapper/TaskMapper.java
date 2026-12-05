package mapper;

import dto.request.TaskRequest;
import dto.response.TaskResponse;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import model.entity.Task;

/**
 * Преобразование между сущностью {@link Task} и DTO.
 *
 * <p>Статическая утилита без состояния: экземпляры создавать нельзя.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TaskMapper {

    /**
     * Создаёт DTO ответа из сущности.
     *
     * @param task сущность задачи; не {@code null}
     * @return DTO для отдачи клиенту
     */
    public static TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getText(),
                task.isStatus(),
                task.getCreatedAt(),
                task.getDueDate()
        );
    }

    /**
     * Создаёт новую, ещё не сохранённую сущность из запроса.
     * Новая задача всегда создаётся невыполненной ({@code status = false}).
     *
     * @param request данные из запроса; не {@code null}
     * @return сущность в состоянии new (без {@code id})
     */
    public static Task toEntity(TaskRequest request) {
        return Task.builder()
                .title(request.title())
                .text(request.text())
                .status(false)
                .dueDate(request.dueDate())
                .build();
    }
}
