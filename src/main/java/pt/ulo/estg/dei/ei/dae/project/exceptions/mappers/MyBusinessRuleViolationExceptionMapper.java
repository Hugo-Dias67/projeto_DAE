package pt.ulo.estg.dei.ei.dae.project.exceptions.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyBusinessRuleViolationException;

import java.util.logging.Logger;

public class MyBusinessRuleViolationExceptionMapper implements ExceptionMapper<MyBusinessRuleViolationException>  {

    private static final Logger logger = Logger.getLogger(MyBusinessRuleViolationException.class.getName());
    @Override
    public Response toResponse(MyBusinessRuleViolationException e) {
        String errorMsg = e.getMessage();
        logger.warning("ERROR: " + errorMsg);
        return Response.status(422)
                .entity(errorMsg)
                .build();
    }
}
