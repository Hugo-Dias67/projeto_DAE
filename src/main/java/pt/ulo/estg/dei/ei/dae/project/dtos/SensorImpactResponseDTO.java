package pt.ulo.estg.dei.ei.dae.project.dtos;

import java.io.Serializable;

public class SensorImpactResponseDTO implements Serializable {

    private int parcelId;

    private int volumeId;

    private String message;

    private String response;

    public SensorImpactResponseDTO() {
    }

    public SensorImpactResponseDTO(int parcelId, int volumeId, String message, String response) {
        this.parcelId = parcelId;
        this.volumeId = volumeId;
        this.message = message;
        this.response = response;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }
}
