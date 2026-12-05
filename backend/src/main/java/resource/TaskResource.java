package resource;

import dto.request.TaskIdsRequest;
import dto.request.TaskRequest;
import dto.response.TaskResponse;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import model.entity.Task;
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
}
