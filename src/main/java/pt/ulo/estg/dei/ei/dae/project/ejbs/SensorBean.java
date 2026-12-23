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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Stateless
public class SensorBean {

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private VolumeBean volumeBean;

    @EJB
    private EmailBean emailBean;

    @EJB
    private AlertBean alertBean;

    @EJB
    private MeasurementBean measurementBean;

    public void create(String id, String type, boolean status) throws MyEntityExistsException, MyEntityNotFoundException, MyConstraintViolationException {
        if (entityManager.find(Sensor.class, id) != null) {
            throw new MyEntityExistsException("Sensor with id " + id + " already exists.");
        }

        try {
            var sensor = new Sensor(id, type, status);
            entityManager.persist(sensor);
            entityManager.flush();
        } catch (ConstraintViolationException e) {
            throw new MyConstraintViolationException(e);
        }
    }

    public String simulateEvent(String sensorId, int parcelId, int volumeId, String type, String value, String timeStamp) throws MyEntityExistsException, MyBusinessRuleViolationException, MyEntityNotFoundException, MyConstraintViolationException {
        Sensor sensor = entityManager.find(Sensor.class, sensorId);
        if (sensor == null) {
            throw new MyEntityNotFoundException("Sensor with id " + sensorId + " not found.");
        }
        if (!sensor.getStatus()) {
            throw new IllegalArgumentException("Sensor " + sensorId + " is not active.");
        }

        Volume volume = sensor.getVolume();
        if (volume == null || volume.getId() != volumeId) {
            throw new IllegalArgumentException("Sensor " + sensorId + " does not belong to volume " + volumeId + ".");
        }
        Parcel parcel = volume.getParcel();
        if (parcel == null || parcel.getId() != parcelId) {
            throw new IllegalArgumentException("Volume " + volumeId + " does not belong to parcel " + parcelId + ".");
        }

        String cleanValue = value.trim();
        String cleanTimestamp = timeStamp.trim();
        measurementBean.create(sensorId, cleanValue, cleanTimestamp);

        String compactValue = cleanValue.replaceAll("\\s+", "");
        String momento = formatMomento(cleanTimestamp);
        String mensagem = String.format("o Volume #%d da encomenda %d sofreu um impacto de %s %s", volume.getId(), parcel.getId(), compactValue, momento);

        if ("aceleracao".equalsIgnoreCase(type.trim())) {
            alertBean.create(volume.getId(), sensorId, cleanValue, cleanTimestamp);

            Client client = parcel.getClient();
            if (client == null || client.getEmail() == null || client.getEmail().isBlank()) {
                throw new IllegalArgumentException("Client for parcel " + parcelId + " has no email.");
            }
        }
        return mensagem;
    }

    private String formatMomento(String rawTimestamp) {

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            LocalDateTime dt = LocalDateTime.parse(rawTimestamp, fmt);
            return dt.toLocalDate().equals(LocalDate.now())
                    ? "hoje às " + dt.format(DateTimeFormatter.ofPattern("HH'h'mm"))
                    : "em " + dt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy 'às' HH'h'mm"));

    }

    public void updateStatus(String id, boolean status) throws MyEntityNotFoundException {
        Sensor sensor = find(id);
        if (sensor == null) {
            throw new MyEntityNotFoundException("Parcel with id " + id + " not found.");
        }

        sensor.setStatus(status);
    }

    public Sensor find(String id) throws MyEntityNotFoundException {
        var sensor = entityManager.find(Sensor.class, id);
        if (sensor == null) {
            throw new MyEntityNotFoundException("Sensor with id " + id + " not found");
        }
        return sensor;
    }

    public List<Sensor> findAllActive() {
        List<Sensor> sensors = entityManager.createNamedQuery(
                "getAllActiveSensors",
                Sensor.class
        ).getResultList();

        for (Sensor sensor : sensors) {
            sensor.getMeasurements().size();
        }

        return sensors;
    }

    public List<Sensor> findAllDisabled() {
        List<Sensor> sensors = entityManager.createNamedQuery(
                        "getDisabledSensors",
                        Sensor.class
                ).getResultList();

        for (Sensor sensor : sensors) {
            sensor.getMeasurements().size();
        }

        return sensors;
    }

    public List<Sensor> findActiveByClient(String clientUsername) {
        List<Sensor> sensors = entityManager.createNamedQuery(
                        "getActiveSensorsByClient",
                        Sensor.class
                ).setParameter("username", clientUsername)
                .getResultList();

        for (Sensor sensor : sensors) {
            sensor.getMeasurements().size();
        }

        return sensors;
    }

    public Sensor findWithMeasurements(String id) throws MyEntityNotFoundException {
        Sensor sensor = find(id);
        sensor.getMeasurements().size();
        return sensor;
    }
}
