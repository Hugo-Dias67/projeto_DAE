package pt.ulo.estg.dei.ei.dae.project.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@NamedQueries({
        @NamedQuery(
                name = "getAllAlerts",
                query = "SELECT a FROM Alert a ORDER BY a.id" // JPQL
        )
})
public class Alert {

    @Id
    private int id;

    @NotNull
    private String managerMessage;

    @NotNull
    private String userMessage;

    @NotNull
    private LocalDateTime timestamp;

    @ManyToOne
    private Volume volume;

    public Alert() {
    }

    public Alert(String managerMessage, String userMessage, LocalDateTime timestamp) {
        this.managerMessage = managerMessage;
        this.userMessage = userMessage;
        this.timestamp = timestamp;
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

    public String getUserMessage() {
        return userMessage;
    }

    public void setUserMessage(String userMessage) {
        this.userMessage = userMessage;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Volume getVolume() {
        return volume;
    }

    public void setVolume(Volume volume) {
        this.volume = volume;
    }
}
