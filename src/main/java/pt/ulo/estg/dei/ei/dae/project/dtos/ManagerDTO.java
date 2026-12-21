package pt.ulo.estg.dei.ei.dae.project.dtos;

import pt.ulo.estg.dei.ei.dae.project.entities.Client;
import pt.ulo.estg.dei.ei.dae.project.entities.Manager;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

public class ManagerDTO implements Serializable {

    private String username;

    private String password, name, email;

    public ManagerDTO() {
    }

    public ManagerDTO(String username, String password, String name, String email) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Converts an entity Manager to a DTO Manager class
    public static ManagerDTO from(Manager manager) {
        return new ManagerDTO(
                manager.getUsername(),
                manager.getPassword(),
                manager.getName(),
                manager.getEmail()
        );
    }
    // converts an entire list of entities into a list of DTOs
    public static List<ManagerDTO> from(List<Manager> managers) {
        return managers.stream()
                .map(ManagerDTO::from)
                .collect(Collectors.toList());
    }
}
