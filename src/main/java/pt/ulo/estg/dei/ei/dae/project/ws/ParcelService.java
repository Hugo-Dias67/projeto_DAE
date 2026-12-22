package pt.ulo.estg.dei.ei.dae.project.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ulo.estg.dei.ei.dae.project.dtos.*;
import pt.ulo.estg.dei.ei.dae.project.ejbs.ParcelBean;
import pt.ulo.estg.dei.ei.dae.project.entities.Parcel;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;
import pt.ulo.estg.dei.ei.dae.project.security.Authenticated;

import java.util.List;
import java.util.stream.Collectors;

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
    @RolesAllowed({"Client"})
    public Response getParcel(@PathParam("id") int id) throws MyEntityNotFoundException {
        var parcel = parcelBean.findWithVolumes(id);

        var principal = securityContext.getUserPrincipal();
        var isManager = securityContext.isUserInRole("Manager");
        String username = parcel.getClient().getUsername();
        if (!isManager && !principal.getName().equals(username)) {
            throw new ForbiddenException("Parcel " + id + " not authorized for " + principal.getName());
        }

        var parcelDTO = ParcelDTO.from(parcel);
        var volumeDTOs = parcel.getVolumes().stream()
                .map(volume -> {
                    var dto = VolumeDTO.from(volume);
                    dto.setAlerts(AlertDTO.from(volume.getAlerts()));
                    dto.setProducts(ProductDTO.from(volume.getProducts()));
                    return dto;
                })
                .collect(Collectors.toList());
        parcelDTO.setVolumes(volumeDTOs);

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
