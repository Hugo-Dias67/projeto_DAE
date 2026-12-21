package pt.ulo.estg.dei.ei.dae.project.ws;

import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ulo.estg.dei.ei.dae.project.dtos.AuthDTO;
import pt.ulo.estg.dei.ei.dae.project.dtos.UserDTO;
import pt.ulo.estg.dei.ei.dae.project.ejbs.UserBean;
import pt.ulo.estg.dei.ei.dae.project.entities.User;
import pt.ulo.estg.dei.ei.dae.project.security.Authenticated;
import pt.ulo.estg.dei.ei.dae.project.security.TokenIssuer;

@Path("auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class AuthService {

    @EJB
    private UserBean userBean;

    @Inject
    private TokenIssuer tokenIssuer;

    @Inject
    private SecurityContext securityContext;

    @POST
    @Path("login")
    public Response login(@Valid AuthDTO auth) throws Exception {
        if (userBean.canLogin(auth.getUsername(), auth.getPassword())) {
            String token = tokenIssuer.issue(auth.getUsername());
            return Response.ok(token).build();
        }
        throw new NotAuthorizedException(auth.getUsername() + " not authorized");
    }

    @GET
    @Path("user")
    @Authenticated
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAuthenticatedUser(){
        String username = securityContext.getUserPrincipal().getName();
        User user = userBean.find(username);
        return Response.ok(UserDTO.from(user)).build();
    }
}
