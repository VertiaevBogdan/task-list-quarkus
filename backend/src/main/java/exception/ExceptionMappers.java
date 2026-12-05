package exception;

import dto.response.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

/**
 * Глобальные обработчики исключений для всех REST-ресурсов.
 *
 * <p>Quarkus находит методы с {@link ServerExceptionMapper} при сборке и вызывает
 * подходящий по типу исключения, когда оно вылетает из метода ресурса.
 * На исключения вне HTTP-запросов (scheduler, обработчики сообщений) не действует.
 */
public class ExceptionMappers {

    /**
     * Превращает {@link TaskNotFoundException} в ответ 404 с телом {@link ErrorResponse}.
     * Ожидаемая ошибка клиента, поэтому не логируется.
     *
     * @param e исключение, выброшенное сервисом
     * @return ответ со статусом 404 и описанием ошибки
     */
    @ServerExceptionMapper
    public RestResponse<ErrorResponse> mapTaskNotFound(TaskNotFoundException e) {
        return RestResponse.status(
                Response.Status.NOT_FOUND,
                new ErrorResponse(404, e.getMessage())
        );
    }
}
