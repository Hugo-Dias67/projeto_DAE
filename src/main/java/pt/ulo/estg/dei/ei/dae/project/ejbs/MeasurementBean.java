package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.entities.Measurement;
import pt.ulo.estg.dei.ei.dae.project.entities.Sensor;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyBusinessRuleViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;

import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class MeasurementBean {

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private SensorBean sensorBean;

    public void create(int id, String sensor_id, String value, LocalDateTime timestamp) throws MyEntityNotFoundException, MyBusinessRuleViolationException, MyConstraintViolationException {
        Sensor sensor = sensorBean.find(sensor_id);
        if (sensor == null) {
            throw new MyEntityNotFoundException("Sensor with id " + sensor_id + " not found.");
        }

        if (sensor.getStatus() == false) {
            throw new MyBusinessRuleViolationException("Sensor " + sensor_id + " is inactive; measurement ignored.");
        }

        try {
            var measurement = new Measurement(id, value, timestamp);
            sensor.addMeasurement(measurement);
            entityManager.persist(measurement);
            entityManager.flush();
        } catch (ConstraintViolationException e) {
            throw new MyConstraintViolationException(e);
        }
    }

    public List<Measurement> findAll() {
        // "getAllMeasurements" is resolved into the correct JPQL statement.
        return entityManager.createNamedQuery(
                "getAllMeasurements",
                Measurement.class
        ).getResultList();
    }

    public Measurement find(int id) throws MyEntityNotFoundException {
        var measurement = entityManager.find(Measurement.class, id);
        if (measurement == null) {
            throw new MyEntityNotFoundException("Measurement with id " + id + " not found");
        }
        return measurement;
    }
}
