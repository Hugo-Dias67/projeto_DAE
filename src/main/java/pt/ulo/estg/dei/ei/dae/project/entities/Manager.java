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
                name = "getAllManagers",
                query = "SELECT m FROM Manager m ORDER BY m.name" // JPQL
        )
})
public class Manager extends User{

    public Manager() {
        super();
    }

    public Manager(String username, String password, String name, String email) {
        super(username, password, name, email);
    }

    public String role() {
        return "MANAGER";
    }
}
