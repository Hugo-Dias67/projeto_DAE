package pt.ulo.estg.dei.ei.dae.project.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ulo.estg.dei.ei.dae.project.dtos.ParcelDTO;
import pt.ulo.estg.dei.ei.dae.project.dtos.VolumeDTO;
import pt.ulo.estg.dei.ei.dae.project.ejbs.ParcelBean;
import pt.ulo.estg.dei.ei.dae.project.entities.Parcel;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;
import pt.ulo.estg.dei.ei.dae.project.security.Authenticated;

import java.util.List;

@Path("parcels") // This service lives at: /api/parcels/...
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
@Authenticated
@RolesAllowed({"Manager"})
public class ParcelService {

    @EJB
    private ParcelBean parcelBean;

    @Context
    private SecurityContext securityContext;

    @GET
    @Path("/")
    public List<ParcelDTO> getAll() {
        List<Parcel> parcels = parcelBean.findAll();
        return ParcelDTO.from(parcels);
    }

    @GET
    @Path("{id}")
    @RolesAllowed({"Manager","Client"})
    public Response getParcel(@PathParam("id") int id) throws MyEntityNotFoundException {
        var parcel = parcelBean.find(id);
        if (parcel == null) {
            throw new MyEntityNotFoundException("Sensor " + id + " not found.");
        }
        var principal = securityContext.getUserPrincipal();
        var isManager = securityContext.isUserInRole("Manager");
        String username = parcel.getClient().getUsername();
        if (!isManager && !principal.getName().equals(username)) {
            throw new ForbiddenException("Volume " + id + " not authorized for " + principal.getName());
        }

        var parcelDTO = ParcelDTO.from(parcel);
        parcelDTO.setVolumes(VolumeDTO.from(parcel.getVolumes()));

        return Response.ok(parcelDTO).build();
    }

    @POST
    @Path("/")
    public Response create(ParcelDTO parcelDTO) throws MyEntityNotFoundException, MyEntityExistsException, MyConstraintViolationException {
        if (parcelDTO == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Parcel data is required.").build();
        }
        parcelBean.create(
                parcelDTO.getId(),
                parcelDTO.getStatus(),
                parcelDTO.getExpeditionDate(),
                parcelDTO.getClientName()
        );
        return Response.status(Response.Status.CREATED)
                .entity(parcelDTO)
                .build();
    }

    @PUT
    @Path("{id}/status")
    public Response updateStatus(@PathParam("id") int id, ParcelDTO parcelDTO) throws MyEntityNotFoundException {
        if (parcelDTO == null || parcelDTO.getStatus() == null || parcelDTO.getStatus().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Status is required.")
                    .build();
        }
        parcelBean.updateStatus(id, parcelDTO.getStatus());
        return Response.status(Response.Status.OK)
                .entity(parcelDTO)
                .build();
    }
}
