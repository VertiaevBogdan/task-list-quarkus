package mapper;

import dto.request.TaskRequest;
import dto.response.TaskResponse;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import model.entity.Task;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TaskMapper {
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

    public static Task toEntity(TaskRequest request) {
        return Task.builder()
                .title(request.title())
                .text(request.text())
                .status(false)
                .dueDate(request.dueDate())
                .build();
    }
}
