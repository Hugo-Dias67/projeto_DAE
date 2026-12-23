package pt.ulo.estg.dei.ei.dae.project.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ulo.estg.dei.ei.dae.project.dtos.*;
import pt.ulo.estg.dei.ei.dae.project.ejbs.SensorBean;
import pt.ulo.estg.dei.ei.dae.project.entities.Parcel;
import pt.ulo.estg.dei.ei.dae.project.entities.Sensor;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyBusinessRuleViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;
import pt.ulo.estg.dei.ei.dae.project.security.Authenticated;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Path("sensors") // This service lives at: /api/sensors/...
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
@Authenticated
@RolesAllowed({"Manager"})
public class SensorService {

    @EJB
    private SensorBean sensorBean;

    @Context
    private SecurityContext securityContext;

    @GET
    @Path("/")
    @RolesAllowed({"Client"})
    public List<SensorDTO> getAll() {
        var principal = securityContext.getUserPrincipal();
        var isManager = securityContext.isUserInRole("Manager");

        List<Sensor> sensors = isManager ? sensorBean.findAllActive() : sensorBean.findActiveByClient(principal.getName());

        List<SensorDTO> sensorDTOs = new ArrayList<>();
        for (Sensor sensor : sensors) {
            var sensorDTO = SensorDTO.from(sensor);
            sensorDTO.setMeasurements(MeasurementDTO.from(sensor.getMeasurements()));
            sensorDTOs.add(sensorDTO);
        }

        return sensorDTOs;
    }

    @GET
    @Path("/disabled")
    public List<SensorDTO> getAllDisabled() {
        List<Sensor> sensors = sensorBean.findAllDisabled();

        List<SensorDTO> sensorDTOs = new ArrayList<>();
        for (Sensor sensor : sensors) {
            var sensorDTO = SensorDTO.from(sensor);
            sensorDTO.setMeasurements(MeasurementDTO.from(sensor.getMeasurements()));
            sensorDTOs.add(sensorDTO);
        }

        return sensorDTOs;
    }

    @GET
    @Path("{id}")
    @RolesAllowed({"Client"})
    public Response getSensor(@PathParam("id") String id) throws MyEntityNotFoundException {
        var sensor = sensorBean.find(id);
        if (sensor == null) {
            throw new MyEntityNotFoundException("Sensor " + id + " not found.");
        }
        var principal = securityContext.getUserPrincipal();
        var isManager = securityContext.isUserInRole("Manager");
        if (!isManager) {
            var volume = sensor.getVolume();
            if (volume == null || !principal.getName().equals(volume.getParcel().getClient().getUsername())) {
                throw new ForbiddenException("Sensor " + id + " not authorized for " + principal.getName());
            }
        }

        var sensorDTO = SensorDTO.from(sensor);
        return Response.status(Response.Status.OK)
                .entity(sensorDTO)
                .build();
    }

    @POST
    @Path("/")
    public Response simulateEvent(SensorImpactRequestDTO sensorImpactRequestDTO) throws MyEntityExistsException, MyBusinessRuleViolationException, MyConstraintViolationException, MyEntityNotFoundException {
        String mensagem = sensorBean.simulateEvent(
                sensorImpactRequestDTO.getSensorId(),
                sensorImpactRequestDTO.getParcelId(),
                sensorImpactRequestDTO.getVolumeId(),
                sensorImpactRequestDTO.getSensorType(),
                sensorImpactRequestDTO.getValue(),
                sensorImpactRequestDTO.getTimestamp()
        );

        return Response.status(Response.Status.OK)
                .entity(Map.of("mensagem", mensagem))
                .build();
    }

    @PUT
    @Path("{id}/status")
    public Response updateStatus(@PathParam("id") String id, SensorDTO sensorDTO) throws MyEntityNotFoundException {
        if (sensorDTO == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Status is required.")
                    .build();
        }
        sensorBean.updateStatus(id, sensorDTO.getStatus());
        return Response.status(Response.Status.OK)
                .entity(sensorDTO)
                .build();
    }
}
