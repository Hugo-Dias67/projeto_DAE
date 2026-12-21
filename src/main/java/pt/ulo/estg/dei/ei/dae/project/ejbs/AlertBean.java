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
import java.util.List;
import java.util.stream.Collectors;

@Stateless
public class AlertBean {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH'h'mm");

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private VolumeBean volumeBean;

    @EJB
    private SensorBean sensorBean;

    @EJB
    private MeasurementBean measurementBean;

    @EJB
    private EmailBean emailBean;

    public void create(int id, int volume_id, String sensor_id, int measurement_id, String value) throws MyEntityExistsException, MyEntityNotFoundException, MyBusinessRuleViolationException, MyConstraintViolationException {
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

        LocalDateTime now = LocalDateTime.now();
        measurementBean.create(measurement_id, sensor_id, value, now);

        Parcel parcel = volume.getParcel();
        String productNames = volume.getProducts().stream().map(Product::getName).collect(Collectors.joining(", "));
        if (productNames.isBlank()) {
            throw new MyEntityNotFoundException("The parcel " + parcel.getId() + " doesn't have products.");
        }

        String managerMessage = "O Volume #" + volume.getId() + " da encomenda " + parcel.getId() + " sofreu um impacto de " + value + " às " + now.format(TIME_FMT);

        String clientMessage = "O produto " + productNames + " que tinha encomendado sofreu um forte impacto.";

        try {
            var alert = new Alert(id, managerMessage, clientMessage, now);
            volume.addAlert(alert);
            entityManager.persist(alert);
            entityManager.flush();
            emailBean.send(parcel.getClient().getEmail(), "Alerta na encomenda #" + parcel.getId(), clientMessage);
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
}
