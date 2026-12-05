package service;

import dto.request.TaskRequest;
import dto.request.UpdateTaskRequest;
import dto.response.TaskResponse;
import exception.TaskNotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import mapper.TaskMapper;
import model.entity.Task;
import repository.TaskRepository;

import java.util.List;

/**
 * Бизнес-операции над задачами. Принимает и возвращает DTO.
 *
 * <p>Каждый публичный метод выполняется в своей транзакции ({@link Transactional} на классе),
 * включая чтение. Изменения managed-сущностей сохраняются при коммите через dirty checking,
 * явный вызов сохранения не нужен.
 */
@Transactional
@ApplicationScoped
public class TaskService {
    private final TaskRepository taskRepository;

    @Inject
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * @param id идентификатор задачи
     * @return найденная задача
     * @throws TaskNotFoundException если задачи с таким {@code id} нет
     */
    public TaskResponse getTaskById(Long id) {
        Task task = findTaskOrThrow(id);
        return TaskMapper.toResponse(task);
    }

    /**
     * Единая точка правила «нет задачи — ошибка» для всех операций по {@code id}.
     *
     * @throws TaskNotFoundException если задачи с таким {@code id} нет
     */
    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    /**
     * Удаляет задачу.
     *
     * @param id идентификатор задачи
     * @throws TaskNotFoundException если задачи с таким {@code id} нет
     */
    public void deleteTaskById(Long id) {
        taskRepository.delete(findTaskOrThrow(id));
    }

    /**
     * Удаляет задачи по списку идентификаторов через persistence context:
     * один {@code SELECT} на загрузку и по одному {@code DELETE} на каждую найденную задачу.
     * Несуществующие id молча пропускаются; пустой список — no-op.
     *
     * @param ids идентификаторы задач; не {@code null}
     * @throws NullPointerException если {@code ids} равен {@code null}
     */
    public void deleteAllById(List<Long> ids) {
        List<Task> tasks = taskRepository.findAllById(ids);
        tasks.forEach(taskRepository::delete);
    }

    /**
     * @return все задачи, отсортированные по {@code id} по возрастанию
     */
    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll().stream().map(TaskMapper::toResponse).toList();
    }

    /**
     * Создаёт новую невыполненную задачу.
     *
     * @param request данные новой задачи; должны быть провалидированы вызывающим кодом
     * @return созданная задача с заполненными {@code id} и {@code createdAt}
     */
    public TaskResponse createTask(TaskRequest request) {
        Task task = TaskMapper.toEntity(request);
        taskRepository.create(task);
        return TaskMapper.toResponse(task);
    }

    /**
     * Переключает статус задачи на противоположный (выполнена ↔ не выполнена).
     *
     * <p>Явного сохранения нет: задача managed, и UPDATE выполняется при коммите
     * через dirty checking. Поэтому {@code updatedAt} в БД обновится уже после
     * формирования ответа.
     *
     * <p>Ограничение: операция «прочитать — инвертировать — записать» не защищена
     * от параллельных вызовов. Два одновременных переключения могут дать lost update
     * (итоговый статус изменится один раз вместо двух).
     *
     * @param id идентификатор задачи
     * @return задача с новым статусом
     * @throws TaskNotFoundException если задачи с таким {@code id} нет
     */
    public TaskResponse switchTaskStatus(Long id) {
        Task task = findTaskOrThrow(id);
        task.setStatus(!task.isStatus());
        return TaskMapper.toResponse(task);
    }

    /**
     * Частично обновляет задачу: меняются только поля, переданные не {@code null}.
     * UPDATE выполняется при коммите через dirty checking.
     *
     * @param id      идентификатор задачи
     * @param request новые значения полей; не {@code null}, должен быть провалидирован
     *                вызывающим кодом
     * @return обновлённая задача
     * @throws TaskNotFoundException если задачи с таким {@code id} нет
     */
    public TaskResponse editTask(Long id, UpdateTaskRequest request) {
        Task task = findTaskOrThrow(id);
        if (request.title() != null) {
            task.setTitle(request.title());
        }
        if (request.text() != null) {
            task.setText(request.text());
        }
        if (request.dueDate() != null) {
            task.setDueDate(request.dueDate());
        }
        return TaskMapper.toResponse(task);
    }

    /**
     * Отмечает задачи выполненными ({@code status = true}). Статус не переключается:
     * уже выполненные задачи остаются выполненными.
     *
     * <p>Задачи загружаются одним запросом; UPDATE выполняется при коммите через
     * dirty checking и только для задач, у которых статус действительно изменился.
     *
     * @param ids идентификаторы задач; не {@code null}
     * @return найденные задачи с новым статусом, отсортированные по {@code id};
     *         несуществующие id пропускаются, поэтому задач может быть меньше, чем id
     * @throws NullPointerException если {@code ids} равен {@code null}
     */
    public List<TaskResponse> markAllAsDoneById(List<Long> ids) {
        List<Task> tasks = taskRepository.findAllById(ids);
        tasks.forEach(task -> task.setStatus(true));
        return tasks.stream().map(TaskMapper::toResponse).toList();
    }
}
