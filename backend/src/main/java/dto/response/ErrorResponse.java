package dto.response;

/**
 * Единый формат тела ответа с ошибкой.
 *
 * <p>Пример: {@code {"status": 404, "message": "Task with id 999 not found"}}.
 *
 * @param status  HTTP-статус ответа (дублирует статус в заголовке для удобства клиента)
 * @param message человекочитаемое описание ошибки
 * @see exception.ExceptionMappers
 */
public record ErrorResponse(int status, String message) {}
