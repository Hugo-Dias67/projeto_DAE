package pt.ulo.estg.dei.ei.dae.project.dtos;

import pt.ulo.estg.dei.ei.dae.project.entities.Measurement;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

public class MeasurementDTO implements Serializable {

    private String value;

    private String timestamp;

    public MeasurementDTO() {
    }

    public MeasurementDTO(String value, String timestamp) {
        this.value = value;
        this.timestamp = timestamp;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    // Converts an entity Measurement to a DTO Mesurement class
    public static MeasurementDTO from(Measurement measurement) {
        return new MeasurementDTO(
                measurement.getValue(),
                measurement.getTimestamp()
        );
    }
    // converts an entire list of entities into a list of DTOs
    public static List<MeasurementDTO> from(List<Measurement> measurements) {
        return measurements.stream()
                .map(MeasurementDTO::from)
                .collect(Collectors.toList());
    }
}
