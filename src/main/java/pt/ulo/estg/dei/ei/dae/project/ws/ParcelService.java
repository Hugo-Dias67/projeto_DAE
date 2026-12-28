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
import pt.ulo.estg.dei.ei.dae.project.ejbs.VolumeBean;
import pt.ulo.estg.dei.ei.dae.project.entities.Parcel;
import pt.ulo.estg.dei.ei.dae.project.entities.Sensor;
import pt.ulo.estg.dei.ei.dae.project.entities.Volume;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyBusinessRuleViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;
import pt.ulo.estg.dei.ei.dae.project.security.Authenticated;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Path("parcels") // This service lives at: /api/parcels/...
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
@Authenticated
@RolesAllowed({"Manager"})
public class ParcelService {

    @EJB
    private ParcelBean parcelBean;

    @EJB
    private VolumeBean volumeBean;

    @Context
    private SecurityContext securityContext;

    @GET
    @Path("/")
    @RolesAllowed({"Client"})
    public List<ParcelDTO> getAll() {
        var principal = securityContext.getUserPrincipal();
        var isManager = securityContext.isUserInRole("Manager");

        List<Parcel> parcels = isManager ? parcelBean.findAll() : parcelBean.findByClient(principal.getName());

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
        List<VolumeDTO> volumeDTOs = new ArrayList<>();

        for (Volume volume : parcel.getVolumes()) {
            var volumeDTO = VolumeDTO.from(volume);
            volumeDTO.setAlerts(AlertDTO.from(volume.getAlerts(), isManager));
            volumeDTOs.add(volumeDTO);
        }

        parcelDTO.setVolumes(volumeDTOs);

        return Response.status(Response.Status.OK)
                .entity(parcelDTO)
                .build();
    }

    @GET
    @Path("{id}/sensors")
    @RolesAllowed({"Client"})
    public Response getParcelSensors(@PathParam("id") int id) throws MyEntityNotFoundException {
        if (securityContext.isUserInRole("Manager")) {
            throw new ForbiddenException("Managers are not authorized to access this endpoint.");
        }

        var parcel = parcelBean.find(id);
        var principal = securityContext.getUserPrincipal();
        String username = parcel.getClient().getUsername();
        if (!principal.getName().equals(username)) {
            throw new ForbiddenException("Parcel " + id + " not authorized for " + principal.getName());
        }

        List<Sensor> sensors = parcelBean.findSensorsByParcel(id);
        List<SensorDTO> sensorDTOs = new ArrayList<>();

        for (Sensor sensor : sensors) {
            var sensorDTO = SensorDTO.from(sensor);
            sensorDTO.setMeasurements(MeasurementDTO.from(sensor.getMeasurements()));
            sensorDTOs.add(sensorDTO);
        }

        return Response.status(Response.Status.OK)
                .entity(sensorDTOs)
                .build();
    }

    @GET
    @Path("/client/{client_username}")
    public Response getClientParcels(@PathParam("client_username") String clientUsername) throws MyEntityNotFoundException {
        var parcel = parcelBean.findByClient(clientUsername);

        return Response.status(Response.Status.OK)
                .entity(ParcelDTO.from(parcel))
                .build();
    }

    @POST
    @Path("/")
    public Response create(ParcelDTO parcelDTO) throws MyBusinessRuleViolationException, MyEntityNotFoundException, MyEntityExistsException, MyConstraintViolationException {
        if (parcelDTO == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Parcel data is required.").build();
        }
        var isManager = securityContext.isUserInRole("Manager");
        Parcel parcel = parcelBean.create(
                parcelDTO.getStatus(),
                parcelDTO.getExpeditionDate(),
                parcelDTO.getClientName(),
                parcelDTO.getVolumes()
        );

        ParcelDTO responseDTO = ParcelDTO.from(parcel);
        List<VolumeDTO> volumeDTOs = new ArrayList<>();

        for (Volume volume : parcel.getVolumes()) {
            VolumeDTO volumeDTO = VolumeDTO.from(volume);
            volumeDTO.setProducts(ProductDTO.from(volume.getProducts()));
            volumeDTO.setSensors(SensorDTO.from(volume.getSensors()));
            volumeDTO.setAlerts(AlertDTO.from(volume.getAlerts(), isManager));
            volumeDTOs.add(volumeDTO);
        }

        responseDTO.setVolumes(volumeDTOs);

        return Response.status(Response.Status.CREATED)
                .entity(responseDTO)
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

    @PUT
    @Path("{id}/volumes")
    public Response createVolume(@PathParam("id") int id, VolumeDTO volumeDTO) throws MyBusinessRuleViolationException, MyEntityNotFoundException, MyEntityExistsException, MyConstraintViolationException {
        if (volumeDTO == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Volume data is required.").build();
        }
        volumeBean.create(
                id,
                volumeDTO.getPackagingType(),
                volumeDTO.getNumber(),
                volumeDTO.getStatus(),
                volumeDTO.getProducts(),
                volumeDTO.getSensors()
        );
        return Response.status(Response.Status.OK)
                .entity(Map.of("mensagem", "Volume adicionado e sensores ativados com sucesso."))
                .build();
    }
}
