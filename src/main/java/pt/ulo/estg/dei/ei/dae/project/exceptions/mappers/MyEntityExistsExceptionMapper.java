package pt.ulo.estg.dei.ei.dae.project.exceptions.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;

import java.util.logging.Logger;

public class MyEntityExistsExceptionMapper implements ExceptionMapper<MyEntityExistsException>  {

    private static final Logger logger = Logger.getLogger(MyEntityExistsException.class.getName());
    @Override
    public Response toResponse(MyEntityExistsException e) {
        String errorMsg = e.getMessage();
        logger.warning("ERROR: " + errorMsg);
        return Response.status(Response.Status.CONFLICT)
                .entity(errorMsg)
                .build();
    }
}
