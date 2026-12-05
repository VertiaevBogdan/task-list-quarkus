package exception;

import dto.response.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

public class ExceptionMappers {
    @ServerExceptionMapper
    public RestResponse<ErrorResponse> mapTaskNotFound(TaskNotFoundException e) {
        return RestResponse.status(
                Response.Status.NOT_FOUND,
                new ErrorResponse(404, e.getMessage())
        );
    }
}
