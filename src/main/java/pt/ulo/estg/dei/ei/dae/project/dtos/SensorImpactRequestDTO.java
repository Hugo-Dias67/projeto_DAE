package pt.ulo.estg.dei.ei.dae.project.dtos;

import java.io.Serializable;

public class SensorImpactRequestDTO implements Serializable {

    private int parcelId, volumeId;

    private String sensorId, value, timestamp;

    public SensorImpactRequestDTO() {
    }

    public SensorImpactRequestDTO(String sensorId, int parcelId, int volumeId, String value, String timestamp) {
        this.sensorId = sensorId;
        this.parcelId = parcelId;
        this.volumeId = volumeId;
        this.value = value;
        this.timestamp = timestamp;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public int getParcelId() {
        return parcelId;
    }

    public void setParcelId(int parcelId) {
        this.parcelId = parcelId;
    }

    public int getVolumeId() {
        return volumeId;
    }

    public void setVolumeId(int volumeId) {
        this.volumeId = volumeId;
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
}
