package resource;

import dto.request.TaskIdsRequest;
import dto.request.TaskRequest;
import dto.response.TaskResponse;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import service.TaskService;

import java.util.List;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Path("/api/tasks")
@Produces(APPLICATION_JSON)
@Consumes(APPLICATION_JSON)
public class TaskResource {
    private final TaskService taskService;

    @Inject
    public TaskResource(TaskService taskService) {
        this.taskService = taskService;
    }

    @GET
    public List<TaskResponse> getAllTasks() {
        return taskService.getAllTasks();
    }

    @GET
    @Path("/{id}")
    public TaskResponse getTaskById(@PathParam("id") Long id) {
        return taskService.getTaskById(id);
    }

    @POST
    public TaskResponse createTask(@Valid @NotNull TaskRequest request) {
        return taskService.createTask(request);
    }

    @DELETE
    @Path("/{id}")
    public void deleteTaskById(@PathParam("id") Long id) {
        taskService.deleteTaskById(id);
    }

    @DELETE
    public void deleteAllById(@NotNull TaskIdsRequest request) {
        taskService.deleteAllById(request.taskIds());
    }
}
