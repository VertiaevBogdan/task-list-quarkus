package service;

import dto.request.TaskRequest;
import dto.response.TaskResponse;
import exception.TaskNotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import mapper.TaskMapper;
import model.entity.Task;
import repository.TaskRepository;

import java.util.List;
import java.util.Optional;

@Transactional
@ApplicationScoped
public class TaskService {
    private final TaskRepository taskRepository;

    @Inject
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public TaskResponse getTaskById(Long id) {
        Task task = findTaskOrThrow(id);
        return TaskMapper.toResponse(task);
    }

    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public void deleteTaskById(Long id) {
        taskRepository.delete(findTaskOrThrow(id));
    }

    public void deleteAllById(List<Long> ids) {
        List<Task> tasks = taskRepository.findAllById(ids);
        tasks.forEach(taskRepository::delete);
    }

    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll().stream().map(TaskMapper::toResponse).toList();
    }

    public TaskResponse createTask(TaskRequest request) {
        Task task = TaskMapper.toEntity(request);
        taskRepository.create(task);
        return TaskMapper.toResponse(task);
    }
}
