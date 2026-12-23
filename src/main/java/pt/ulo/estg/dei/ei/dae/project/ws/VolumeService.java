package pt.ulo.estg.dei.ei.dae.project.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ulo.estg.dei.ei.dae.project.dtos.*;
import pt.ulo.estg.dei.ei.dae.project.ejbs.VolumeBean;
import pt.ulo.estg.dei.ei.dae.project.entities.Sensor;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;
import pt.ulo.estg.dei.ei.dae.project.security.Authenticated;

import java.util.ArrayList;
import java.util.List;

@Path("volumes") // This service lives at: /api/volumes/...
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
@Authenticated
@RolesAllowed({"Manager"})
public class VolumeService {

    @EJB
    private VolumeBean volumeBean;

    @Context
    private SecurityContext securityContext;

    @GET
    @Path("{id}")
    @RolesAllowed({"Manager", "Client"})
    public Response getVolume(@PathParam("id") int id) throws MyEntityNotFoundException {
        var volume = volumeBean.findWithProducts(id);
        if(volume == null) {
            throw new MyEntityNotFoundException("Volume " + id + " not found.");
        }
        var principal = securityContext.getUserPrincipal();
        var isManager = securityContext.isUserInRole("Manager");
        String username = volume.getParcel().getClient().getUsername();
        if (!isManager && !principal.getName().equals(username)) {
            throw new ForbiddenException("Volume " + id + " not authorized for " + principal.getName());
        }

        var volumeDTO = VolumeDTO.from(volume);
        volumeDTO.setProducts(ProductDTO.from(volume.getProducts()));
        volumeDTO.setAlerts(AlertDTO.from(volume.getAlerts()));
        List<SensorDTO> sensorDTOs = new ArrayList<>();
        for (Sensor sensor : volume.getSensors()) {
            var sensorDTO = SensorDTO.from(sensor);
            sensorDTO.setMeasurements(MeasurementDTO.from(sensor.getMeasurements()));
            sensorDTOs.add(sensorDTO);
        }
        volumeDTO.setSensors(sensorDTOs);

        return Response.status(Response.Status.OK)
                .entity(volumeDTO)
                .build();
    }

    @POST
    @Path("/")
    public Response create(VolumeDTO volumeDTO) throws MyEntityNotFoundException, MyEntityExistsException, MyConstraintViolationException {
        if (volumeDTO == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Volume data is required.").build();
        }
        volumeBean.create(
                volumeDTO.getParcelId(),
                volumeDTO.getPackagingType(),
                volumeDTO.getNumber(),
                volumeDTO.getStatus(),
                volumeDTO.getProducts(),
                volumeDTO.getSensors()
        );
        return Response.status(Response.Status.CREATED)
                .entity(volumeDTO)
                .build();
    }

    @PUT
    @Path("{id}/status")
    public Response updateStatus(@PathParam("id") int id, VolumeDTO volumeDTO) throws MyEntityNotFoundException {
        if (volumeDTO == null || volumeDTO.getStatus() == null || volumeDTO.getStatus().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Status is required.")
                    .build();
        }
        volumeBean.updateStatus(id, volumeDTO.getStatus());
        return Response.status(Response.Status.OK)
                .entity(volumeDTO)
                .build();
    }
}
