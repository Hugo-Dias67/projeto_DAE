package pt.ulo.estg.dei.ei.dae.project.dtos;

import pt.ulo.estg.dei.ei.dae.project.entities.Measurement;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class MeasurementDTO implements Serializable {

    private int id;

    private String value;

    private LocalDateTime timestamp;

    private String sensorType, sensorId;

    private int volumeId, parcelId;

    public MeasurementDTO() {
    }

    public MeasurementDTO(int id, String value, LocalDateTime timestamp, String sensorId, String sensorType, int volumeId, int parcelId) {
        this.id = id;
        this.value = value;
        this.timestamp = timestamp;
        this.sensorId = sensorId;
        this.sensorType = sensorType;
        this.volumeId = volumeId;
        this.parcelId = parcelId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public String getSensorType() {
        return sensorType;
    }

    public void setSensorType(String sensorType) {
        this.sensorType = sensorType;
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

    // Converts an entity Measurement to a DTO Mesurement class
    public static MeasurementDTO from(Measurement measurement) {
        return new MeasurementDTO(
                measurement.getId(),
                measurement.getValue(),
                measurement.getTimestamp(),
                measurement.getSensor().getId(),
                measurement.getSensor().getType(),
                measurement.getSensor().getVolume().getId(),
                measurement.getSensor().getVolume().getParcel().getId()
        );
    }
    // converts an entire list of entities into a list of DTOs
    public static List<MeasurementDTO> from(List<Measurement> measurements) {
        return measurements.stream()
                .map(MeasurementDTO::from)
                .collect(Collectors.toList());
    }
}
