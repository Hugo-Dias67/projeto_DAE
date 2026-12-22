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
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Stateless
public class MeasurementBean {

    private static final Pattern NUMBER_PATTERN = Pattern.compile("-?\\d+(?:[.,]\\d+)?");

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private SensorBean sensorBean;

    @EJB
    private AlertBean alertBean;

    public void create(String sensor_id, String value, String timestamp) throws MyEntityExistsException, MyEntityNotFoundException, MyBusinessRuleViolationException, MyConstraintViolationException {
        Sensor sensor = sensorBean.find(sensor_id);
        if (sensor == null) {
            throw new MyEntityNotFoundException("Sensor with id " + sensor_id + " not found.");
        }

        if (sensor.getStatus() == false) {
            throw new MyBusinessRuleViolationException("Sensor " + sensor_id + " is inactive; measurement ignored.");
        }

        try {
            var measurement = new Measurement(value, timestamp);
            sensor.addMeasurement(measurement);
            entityManager.persist(measurement);
            entityManager.flush();
        } catch (ConstraintViolationException e) {
            throw new MyConstraintViolationException(e);
        }

        boolean outOfRange = checkThresholds(sensor.getType(), value);
        if (outOfRange) {
            alertBean.create(sensor.getVolume().getId(), sensor_id, value, timestamp);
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

    private boolean checkThresholds(String type, String value) {
        if ("temperatura".equalsIgnoreCase(type)) {
            Double tempValue = extractNumber(value);
            return tempValue != null && (tempValue < -20 || tempValue > 50);
        } else if ("aceleracao".equalsIgnoreCase(type)) {
            Double accelValue = extractNumber(value);
            return accelValue != null && (accelValue < 0 || accelValue > 10);
        } else if ("pressao".equalsIgnoreCase(type)) {
            Double pressureValue = extractNumber(value);
            return pressureValue != null && (pressureValue < 950 || pressureValue > 1050);
        }
        return false;
    }

    private Double extractNumber(String value) {
        if (value == null) {
            return null;
        }
        Matcher matcher = NUMBER_PATTERN.matcher(value);
        if (!matcher.find()) {
            return null;
        }
        return Double.parseDouble(matcher.group().replace(",", "."));
    }
}
