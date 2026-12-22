package pt.ulo.estg.dei.ei.dae.project.dtos;

import pt.ulo.estg.dei.ei.dae.project.entities.Sensor;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

public class SensorDTO implements Serializable {

    private String id, type;

    private boolean status;

    private int volumeId, parcelId;

    private List<MeasurementDTO> measurements;

    public SensorDTO() {
    }

    public SensorDTO(String id, String type, boolean status, int volumeId, int parcelId) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.volumeId = volumeId;
        this.parcelId = parcelId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean getStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public int getVolumeId() {
        return volumeId;
    }

    public void setVolumeId(int volumeId) {
        this.volumeId = volumeId;
    }

    public int getParcelId() {
        return parcelId;
    }

    public void setParcelId(int parcelId) {
        this.parcelId = parcelId;
    }

    public List<MeasurementDTO> getMeasurements() {
        return measurements;
    }

    public void setMeasurements(List<MeasurementDTO> measurements) {
        this.measurements = measurements;
    }

    // Converts an entity Sensor to a DTO Sensor class
    public static SensorDTO from(Sensor sensor) {
        int volumeId = 0;
        int parcelId = 0;

        if (sensor.getVolume() != null) {
            volumeId = sensor.getVolume().getId();
            if (sensor.getVolume().getParcel() != null) {
                parcelId = sensor.getVolume().getParcel().getId();
            }
        }

        return new SensorDTO(
                sensor.getId(),
                sensor.getType(),
                sensor.getStatus(),
                volumeId,
                parcelId
        );
    }

    // converts an entire list of entities into a list of DTOs
    public static List<SensorDTO> from(List<Sensor> sensors) {
        return sensors.stream()
                .map(SensorDTO::from)
                .collect(Collectors.toList());
    }
}
