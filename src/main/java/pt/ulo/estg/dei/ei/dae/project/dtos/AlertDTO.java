package pt.ulo.estg.dei.ei.dae.project.dtos;

import pt.ulo.estg.dei.ei.dae.project.entities.Alert;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class AlertDTO implements Serializable {

    private int id;

    private String managerMessage, clientMessage, clientName;

    private LocalDateTime timestamp;

    private int volumeId, parcelId;

    public AlertDTO() {
    }

    public AlertDTO(int id, String managerMessage, String clientMessage, LocalDateTime timestamp, int volumeId, int parcelId, String clientName) {
        this.id = id;
        this.managerMessage = managerMessage;
        this.clientMessage = clientMessage;
        this.timestamp = timestamp;
        this.volumeId = volumeId;
        this.parcelId = parcelId;
        this.clientName = clientName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getManagerMessage() {
        return managerMessage;
    }

    public void setManagerMessage(String managerMessage) {
        this.managerMessage = managerMessage;
    }

    public String getClientMessage() {
        return clientMessage;
    }

    public void setClientMessage(String clientMessage) {
        this.clientMessage = clientMessage;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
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

    // Converts an entity Alert to a DTO Alert class
    public static AlertDTO from(Alert alert) {
        return new AlertDTO(
                alert.getId(),
                alert.getManagerMessage(),
                alert.getClientMessage(),
                alert.getTimestamp(),
                alert.getVolume().getId(),
                alert.getVolume().getParcel().getId(),
                alert.getVolume().getParcel().getClient().getName()
        );
    }

    // converts an entire list of entities into a list of DTOs
    public static List<AlertDTO> from(List<Alert> alerts) {
        return alerts.stream()
                .map(AlertDTO::from)
                .collect(Collectors.toList());
    }
}
