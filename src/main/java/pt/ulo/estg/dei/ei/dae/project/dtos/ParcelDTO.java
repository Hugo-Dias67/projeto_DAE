package pt.ulo.estg.dei.ei.dae.project.dtos;

import pt.ulo.estg.dei.ei.dae.project.entities.Parcel;
import pt.ulo.estg.dei.ei.dae.project.entities.Volume;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ParcelDTO implements Serializable {

    private int id;

    private String status, clientName;

    private LocalDate expeditionDate;

    private int numberOfVolumes;

    private boolean alert;

    private List<VolumeDTO> volumes;

    public ParcelDTO() {
    }

    public ParcelDTO(int id, String status, String clientName, LocalDate expeditionDate, int numberOfVolumes, boolean alert) {
        this.id = id;
        this.status = status;
        this.clientName = clientName;
        this.expeditionDate = expeditionDate;
        this.numberOfVolumes = numberOfVolumes;
        this.alert = alert;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public LocalDate getExpeditionDate() {
        return expeditionDate;
    }

    public void setExpeditionDate(LocalDate expeditionDate) {
        this.expeditionDate = expeditionDate;
    }

    public int getNumberOfVolumes() {
        return numberOfVolumes;
    }

    public void setNumberOfVolumes(int numberOfVolumes) {
        this.numberOfVolumes = numberOfVolumes;
    }

    public boolean isAlert() {
        return alert;
    }

    public void setAlert(boolean alert) {
        this.alert = alert;
    }

    public List<VolumeDTO> getVolumes() {
        return volumes;
    }

    public void setVolumes(List<VolumeDTO> volumes) {
        this.volumes = volumes;
    }

    // Converts an entity Parcel to a DTO Parcel class
    public static ParcelDTO from(Parcel parcel) {
        return new ParcelDTO(
                parcel.getId(),
                parcel.getStatus(),
                parcel.getClient().getName(),
                parcel.getExpeditionDate(),
                parcel.getVolumes().size(),
                parcel.hasAlert()
        );
    }

    // converts an entire list of entities into a list of DTOs
    public static List<ParcelDTO> from(List<Parcel> parcels) {
        return parcels.stream()
                .map(ParcelDTO::from)
                .collect(Collectors.toList());
    }
}
