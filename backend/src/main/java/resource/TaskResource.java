package resource;

import dto.request.TaskIdsRequest;
import dto.request.TaskRequest;
import dto.request.UpdateTaskRequest;
import dto.response.TaskResponse;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import service.TaskService;

import java.util.List;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

/**
 * REST API задач: {@code /api/tasks}.
 *
 * <p>Ошибки: 400 — нарушение валидации тела запроса,
 * 404 — задача не найдена (тело {@link dto.response.ErrorResponse}).
 */
@Path("/api/tasks")
@Produces(APPLICATION_JSON)
@Consumes(APPLICATION_JSON)
public class TaskResource {
    private final TaskService taskService;

    @Inject
    public TaskResource(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * {@code GET /api/tasks}
     *
     * @return 200 и все задачи, отсортированные по {@code id}
     */
    @GET
    public List<TaskResponse> getAllTasks() {
        return taskService.getAllTasks();
    }

    /**
     * {@code GET /api/tasks/{id}}
     *
     * @param id идентификатор задачи
     * @return 200 и задача; 404, если задачи нет
     */
    @GET
    @Path("/{id}")
    public TaskResponse getTaskById(@PathParam("id") Long id) {
        return taskService.getTaskById(id);
    }

    /**
     * {@code POST /api/tasks}
     *
     * <p>Возвращает 200, а не 201, — для совместимости со Spring-версией API.
     *
     * @param request данные новой задачи
     * @return 200 и созданная задача; 400, если тело отсутствует или не проходит валидацию
     */
    @POST
    public TaskResponse createTask(@Valid @NotNull TaskRequest request) {
        return taskService.createTask(request);
    }

    /**
     * {@code DELETE /api/tasks/{id}}
     *
     * <p>Ответ: 204 при успехе; 404, если задачи нет.
     *
     * @param id идентификатор задачи
     */
    @DELETE
    @Path("/{id}")
    public void deleteTaskById(@PathParam("id") Long id) {
        taskService.deleteTaskById(id);
    }

    /**
     * {@code DELETE /api/tasks} с телом {@code {"taskIds": [...]}}
     *
     * <p>Тело у DELETE оставлено для совместимости со Spring-версией API;
     * часть прокси и клиентов может его отбрасывать.
     *
     * <p>Ответ: 204, даже если часть id не существует; 400, если тело отсутствует.
     *
     * @param request идентификаторы удаляемых задач
     */
    @DELETE
    public void deleteAllById(@Valid @NotNull TaskIdsRequest request) {
        taskService.deleteAllById(request.taskIds());
    }

    /**
     * {@code PATCH /api/tasks/{id}/status}, без тела.
     *
     * <p>Переключает статус задачи на противоположный. Повторный вызов возвращает
     * исходный статус, поэтому операция не идемпотентна.
     *
     * @param id идентификатор задачи
     * @return 200 и задача с новым статусом; 404, если задачи нет
     */
    @PATCH
    @Path("/{id}/status")
    public TaskResponse switchTaskStatus(@PathParam("id") Long id) {
        return taskService.switchTaskStatus(id);
    }

    /**
     * {@code PATCH /api/tasks/{id}}: частичное обновление задачи.
     *
     * <p>Меняются только переданные поля; отсутствующие или {@code null} остаются как есть.
     * Фронт отправляет только {@code title} и {@code text}, поэтому {@code dueDate}
     * при редактировании с фронта сохраняется.
     *
     * @param id      идентификатор задачи
     * @param request новые значения полей
     * @return 200 и обновлённая задача; 400 при нарушении валидации; 404, если задачи нет
     */
    @PATCH
    @Path("/{id}")
    public TaskResponse editTask(@PathParam("id") Long id, @Valid @NotNull UpdateTaskRequest request) {
        return taskService.editTask(id, request);
    }

    /**
     * {@code PATCH /api/tasks} с телом {@code {"taskIds": [...]}}: отметить задачи выполненными.
     *
     * <p>Идемпотентен: повторный вызов с теми же id ничего не меняет
     * (в отличие от {@code PATCH /{id}/status}, который переключает статус).
     *
     * @param request идентификаторы задач
     * @return 200 и обновлённые задачи, отсортированные по {@code id}; несуществующие
     *         id пропускаются. 400, если тело или {@code taskIds} отсутствуют
     */
    @PATCH
    public List<TaskResponse> markAllAsDoneById(@Valid @NotNull TaskIdsRequest request) {
        return taskService.markAllAsDoneById(request.taskIds());
    }
}
