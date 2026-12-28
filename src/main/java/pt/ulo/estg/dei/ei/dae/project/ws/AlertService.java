package pt.ulo.estg.dei.ei.dae.project.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import pt.ulo.estg.dei.ei.dae.project.dtos.AlertDTO;
import pt.ulo.estg.dei.ei.dae.project.ejbs.AlertBean;
import pt.ulo.estg.dei.ei.dae.project.entities.Alert;
import pt.ulo.estg.dei.ei.dae.project.security.Authenticated;

import java.util.List;

@Path("alerts") // This service lives at: /api/volumes/...
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
@Authenticated
@RolesAllowed({"Manager"})
public class AlertService {

    @EJB
    private AlertBean alertBean;

    @Context
    private SecurityContext securityContext;

    @GET
    @Path("/")
    @RolesAllowed({"Client"})
    public List<AlertDTO> getAll() {
        var isManager = securityContext.isUserInRole("Manager");
        List<Alert> alerts = alertBean.findAll();

        return AlertDTO.from(alerts, isManager);
    }
}
