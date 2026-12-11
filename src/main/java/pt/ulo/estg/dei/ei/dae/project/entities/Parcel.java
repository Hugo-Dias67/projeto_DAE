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
    private long id;

    @NotNull
    private String state;

    private LocalDate expeditionDate;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @OneToMany(mappedBy = "parcel")
    private List<Volume> volumes = new ArrayList<>();

    public Parcel() {
    }

    public Parcel(long id, String state, LocalDate expeditionDate, Client client, List<Volume> volumes) {
        this.id = id;
        this.state = state;
        this.expeditionDate = expeditionDate;
        this.client = client;
        this.volumes = volumes;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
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
}
