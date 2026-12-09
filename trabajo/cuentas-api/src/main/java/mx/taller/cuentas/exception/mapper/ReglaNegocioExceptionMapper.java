package mx.taller.cuentas.exception.mapper;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import mx.taller.cuentas.dto.ErrorDto;
import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.exception.ReglaNegocioException;

@Provider
public class ReglaNegocioExceptionMapper implements ExceptionMapper<ReglaNegocioException> {

    @Override
    public Response toResponse(ReglaNegocioException exception) {
        Response.Status status = exception instanceof DatoInvalidoException
                ? Response.Status.BAD_REQUEST
                : Response.Status.CONFLICT;
        ErrorDto errorDto = new ErrorDto(ErrorDto.codigoDe(exception), exception.getMessage());

        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(errorDto)
                .build();
    }
}