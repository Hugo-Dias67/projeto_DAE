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
import pt.ulo.estg.dei.ei.dae.project.dtos.ParcelDTO;
import pt.ulo.estg.dei.ei.dae.project.dtos.UserDTO;
import pt.ulo.estg.dei.ei.dae.project.ejbs.UserBean;
import pt.ulo.estg.dei.ei.dae.project.entities.Parcel;
import pt.ulo.estg.dei.ei.dae.project.entities.User;
import pt.ulo.estg.dei.ei.dae.project.security.Authenticated;

import java.util.List;

@Path("users")
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
@Authenticated
@RolesAllowed({"Manager"})
public class UserService {
    @EJB
    private UserBean userBean;

    @Context
    private SecurityContext securityContext;

    @GET
    @Path("/")
    @RolesAllowed({"Manager"})
    public List<UserDTO> getAll() {
        List<User> users = userBean.findAll();

        return UserDTO.from(users);
    }
}
