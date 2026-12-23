package pt.ulo.estg.dei.ei.dae.project.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

@Entity
@NamedQueries({
        @NamedQuery(
                name = "getAllActiveSensors",
                query = "SELECT s FROM Sensor s WHERE s.status = true ORDER BY s.id" // JPQL
        ),
        @NamedQuery(
                name = "getDisabledSensors",
                query = "SELECT s FROM Sensor s WHERE s.status = false AND s.volume IS NULL ORDER BY s.id" // JPQL
        ),
        @NamedQuery(
                name = "getActiveSensorsByClient",
                query = "SELECT s FROM Sensor s WHERE s.status = true AND s.volume.parcel.client.username = :username ORDER BY s.id" // JPQL
        ),
        @NamedQuery(
                name = "getAllSensorsByParcel",
                query = "SELECT s FROM Sensor s WHERE s.volume.parcel.id = :parcelId ORDER BY s.id" // JPQL
        )
})
public class Sensor {

    @Id
    private String id;

    @NotNull
    private String type;

    private boolean status;

    @ManyToOne
    @JoinColumn(name = "volume_id")
    private Volume volume;

    @OneToMany(mappedBy = "sensor")
    private List<Measurement> measurements = new ArrayList<>();

    public Sensor() {
    }

    public Sensor(String id, String type, boolean status) {
        this.id = id;
        this.type = type;
        this.status = status;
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

    public Volume getVolume() {
        return volume;
    }

    public void setVolume(Volume volume) {
        this.volume = volume;
    }

    public List<Measurement> getMeasurements() {
        return measurements;
    }

    public void setMeasurements(List<Measurement> measurements) {
        this.measurements = measurements;
    }

    public void addMeasurement(Measurement measurement) {
        measurements.add(measurement);
        measurement.setSensor(this);
    }
}
