package pt.ulo.estg.dei.ei.dae.project.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

@Entity
@NamedQueries({
        @NamedQuery(
                name = "getAllClients",
                query = "SELECT s FROM Client s ORDER BY s.name" // JPQL
        )
})
public class Client extends User{

    @OneToMany(mappedBy = "client")
    private List<Parcel> parcels = new ArrayList<>();

    public Client() {
        super();
    }

    public Client(String username, String password, String name, String email) {
        super(username, password, name, email);
    }

    public List<Parcel> getParcels() {
        return parcels;
    }

    public void setParcels(List<Parcel> parcels) {
        this.parcels = parcels;
    }

    public void addParcel(Parcel parcel){
        parcels.add(parcel);
    }

    public String role() {
        return "CLIENT";
    }
}