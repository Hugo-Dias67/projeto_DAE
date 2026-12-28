package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.entities.*;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyBusinessRuleViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
public class AlertBean {

    private static final DateTimeFormatter TIMESTAMP_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH'h'mm");

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private VolumeBean volumeBean;

    @EJB
    private SensorBean sensorBean;

    @EJB
    private ManagerBean managerBean;

    @EJB
    private EmailBean emailBean;

    public void create(int volume_id, String sensor_id, String value, String timestamp) throws MyEntityExistsException, MyEntityNotFoundException, MyBusinessRuleViolationException, MyConstraintViolationException {
        Volume volume = volumeBean.find(volume_id);
        if(volume == null){
            throw new MyEntityNotFoundException("Volume with id " + volume_id + " not found.");
        }

        Sensor sensor = sensorBean.find(sensor_id);
        if(sensor == null){
            throw new MyEntityNotFoundException("Sensor with id " + sensor_id + " not found.");
        }

        if (sensor.getVolume().getId() != volume.getId()) {
            throw new MyBusinessRuleViolationException("Sensor " + sensor_id + " does not belong to volume " + volume_id + ".");
        }

        if (VolumeBean.DELIVERED_STATUS.equalsIgnoreCase(volume.getStatus())) {
            throw new MyBusinessRuleViolationException("Volume " + volume_id + " has already been delivered; alert ignored.");
        }

        Parcel parcel = volume.getParcel();
        String productNames = volume.getProducts().stream().map(Product::getName).collect(Collectors.joining(", "));
        if (productNames.isBlank()) {
            throw new MyEntityNotFoundException("The parcel " + parcel.getId() + " doesn't have products.");
        }

        String finalTimestamp = (timestamp == null || timestamp.isBlank()) ? LocalDateTime.now().format(TIMESTAMP_FMT) : timestamp.trim();
        String hour = formatHour(finalTimestamp);

        String managerMessage = buildManagerMessage(sensor.getType(), volume.getNumber(), parcel.getId(), sensor_id, value, hour);
        String clientMessage = buildClientMessage(sensor.getType(), productNames, value);

        String managerEmail = managerBean.find("admin").getEmail();

        try {
            var alert = new Alert(managerMessage, clientMessage, finalTimestamp);
            volume.addAlert(alert);
            entityManager.persist(alert);
            entityManager.flush();
            emailBean.send(parcel.getClient().getEmail(), "Alerta na encomenda #" + parcel.getId(), clientMessage);
            emailBean.send(managerEmail, "Alerta na encomenda #" + parcel.getId(), managerMessage);
        } catch (ConstraintViolationException e) {
            throw new MyConstraintViolationException(e);
        }
    }

    public List<Alert> findAll() {
        // "getAllAlerts" is resolved into the correct JPQL statement.
        return entityManager.createNamedQuery(
                "getAllAlerts",
                Alert.class
        ).getResultList();
    }

    public Alert find(int id) throws MyEntityNotFoundException {
        var alert = entityManager.find(Alert.class, id);
        if (alert == null) {
            throw new MyEntityNotFoundException("Alert with id " + id + " not found");
        }
        return alert;
    }

    private String buildManagerMessage(String type, int volumeNumber, int parcelId, String sensorId, String value, String hour) {
        if ("temperatura".equalsIgnoreCase(type)) {
            return "O Volume #" + volumeNumber + " da encomenda " + parcelId
                    + " registou uma temperatura fora dos limites (" + value + ") às " + hour + ".";
        } else if ("aceleracao".equalsIgnoreCase(type)) {
            return "O Volume #" + volumeNumber + " da encomenda " + parcelId
                    + " sofreu um impacto de " + value + " às " + hour + ".";
        } else if ("pressao".equalsIgnoreCase(type)) {
            return "O Volume #" + volumeNumber + " da encomenda " + parcelId
                    + " registou uma pressão fora dos limites (" + value + ") às " + hour + ".";
        }
        return "O Volume #" + volumeNumber + " da encomenda " + parcelId
                + " registou um valor fora dos limites (" + value + ") no sensor " + sensorId + " às " + hour + ".";
    }

    private String buildClientMessage(String type, String productNames, String value) {
        if ("temperatura".equalsIgnoreCase(type)) {
            return "O produto " + productNames + " que tinha encomendado esteve sujeito a uma temperatura fora dos limites (" + value + ").";
        } else if ("aceleracao".equalsIgnoreCase(type)) {
            return "O produto " + productNames + " que tinha encomendado sofreu um forte impacto.";
        } else if ("pressao".equalsIgnoreCase(type)) {
            return "O produto " + productNames + " que tinha encomendado esteve sujeito a uma pressão fora dos limites (" + value + ").";
        }
        return "O produto " + productNames + " que tinha encomendado registou um alerta.";
    }

    private String formatHour(String timestamp) {
        try {
            return LocalDateTime.parse(timestamp, TIMESTAMP_FMT).format(TIME_FMT);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDateTime.parse(timestamp).format(TIME_FMT);
        } catch (DateTimeParseException ignored) {
        }
        return timestamp;
    }
}
