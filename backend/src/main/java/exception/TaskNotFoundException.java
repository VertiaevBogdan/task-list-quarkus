package exception;

/**
 * Задача с указанным идентификатором не найдена.
 *
 * <p>Unchecked, поэтому при выбросе внутри {@code @Transactional} транзакция откатывается.
 * В HTTP-слое превращается в 404 через {@link ExceptionMappers}.
 */
public class TaskNotFoundException extends RuntimeException {
    private final Long taskId;

    /**
     * @param taskId идентификатор задачи, которую не удалось найти;
     *               используется в сообщении об ошибке
     */
    public TaskNotFoundException(Long taskId) {
        super("Task with id " + taskId + " not found" );
        this.taskId = taskId;
    }

    public Long getTaskId() {
        return taskId;
    }
}
