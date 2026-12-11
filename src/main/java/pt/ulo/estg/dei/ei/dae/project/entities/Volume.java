package pt.ulo.estg.dei.ei.dae.project.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

@Entity
@NamedQueries({
        @NamedQuery(
                name = "getAllVolumes",
                query = "SELECT v FROM Volume v ORDER BY v.id" // JPQL
        )
})
public class Volume {

    @Id
    private long id;

    @NotNull
    private String packageType;

    private String state;

    @ManyToOne
    @JoinColumn(name = "parcel_id")
    private Parcel parcel;

    @OneToMany(mappedBy = "volume")
    private List<Product> products = new ArrayList<>();

    @OneToMany(mappedBy = "volume")
    private List<Sensor> sensors = new ArrayList<>();

    @OneToMany(mappedBy = "volume")
    private List<Alert> alerts = new ArrayList<>();
}
