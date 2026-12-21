package pt.ulo.estg.dei.ei.dae.project.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@NamedQueries({
        @NamedQuery(
                name = "getAllParcels",
                query = "SELECT p FROM Parcel p ORDER BY p.id" // JPQL
        )
})
public class Parcel {

    @Id
    private int id;

    @NotNull
    private String status;

    private LocalDate expeditionDate;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @OneToMany(mappedBy = "parcel")
    private List<Volume> volumes = new ArrayList<>();

    public Parcel() {
    }

    public Parcel(int id, String status, LocalDate expeditionDate, Client client) {
        this.id = id;
        this.status = status;
        this.expeditionDate = expeditionDate;
        this.client = client;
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

    public LocalDate getExpeditionDate() {
        return expeditionDate;
    }

    public void setExpeditionDate(LocalDate expeditionDate) {
        this.expeditionDate = expeditionDate;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public List<Volume> getVolumes() {
        return volumes;
    }

    public void setVolumes(List<Volume> volumes) {
        this.volumes = volumes;
    }

    public void addVolume(Volume volume){
        volumes.add(volume);
        volume.setParcel(this);
    }

    public boolean hasAlert() {
        if (volumes == null) {
            return false;
        }
        return volumes.stream().anyMatch(v -> v.getAlerts() != null && !v.getAlerts().isEmpty());
    }
}
