package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.entities.Alert;
import pt.ulo.estg.dei.ei.dae.project.entities.Measurement;
import pt.ulo.estg.dei.ei.dae.project.entities.Sensor;
import pt.ulo.estg.dei.ei.dae.project.entities.Volume;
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

    public void simulateEvent(String sensorId, int parcelId, int volumeId, String type, String value, String timeStamp) throws MyEntityExistsException, MyEntityNotFoundException, MyConstraintViolationException {


    }

    public void updateStatus(String id, boolean status) throws MyEntityNotFoundException {
        Sensor sensor = find(id);
        if (sensor == null) {
            throw new MyEntityNotFoundException("Parcel with id " + id + " not found.");
        }

        sensor.setStatus(status);
    }

    public List<Sensor> findAll() {
        // "getAllSensors" is resolved into the correct JPQL statement.
        return entityManager.createNamedQuery(
                "getAllSensors",
                Sensor.class
        ).getResultList();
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
                        "getActiveSensors",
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
