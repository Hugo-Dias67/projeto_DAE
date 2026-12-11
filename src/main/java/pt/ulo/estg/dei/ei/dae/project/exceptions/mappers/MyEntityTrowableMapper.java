package pt.ulo.estg.dei.ei.dae.project.exceptions.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityThrowable;

import java.util.logging.Logger;

public class MyEntityTrowableMapper implements ExceptionMapper<MyEntityThrowable> {

    private static final Logger logger = Logger.getLogger(MyEntityThrowable.class.getName());
    @Override
    public Response toResponse(MyEntityThrowable e) {
        String errorMsg = e.getMessage();
        logger.warning("ERROR: " + errorMsg);
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(errorMsg)
                .build();
    }
}
