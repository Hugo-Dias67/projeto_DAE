package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.dtos.ProductDTO;
import pt.ulo.estg.dei.ei.dae.project.dtos.SensorDTO;
import pt.ulo.estg.dei.ei.dae.project.entities.Parcel;
import pt.ulo.estg.dei.ei.dae.project.entities.Product;
import pt.ulo.estg.dei.ei.dae.project.entities.Sensor;
import pt.ulo.estg.dei.ei.dae.project.entities.Volume;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyBusinessRuleViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Stateless
public class VolumeBean {

    public static final String DELIVERED_STATUS = "entregue ao cliente";
    public static final String READY_STATUS = "pronto para expedir";
    public static final String IN_DISTRIBUTION_STATUS = "em distribuição";
    public static final String PARTIALLY_DELIVERED_STATUS = "parcialmente entregue";

    private static final DateTimeFormatter TIMESTAMP_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private ParcelBean parcelBean;

    @EJB
    private MeasurementBean measurementBean;

    public void create(int parcel_id, String packaging_type, int number, String status, List<ProductDTO> products, List<SensorDTO> sensors) throws MyBusinessRuleViolationException, MyEntityNotFoundException, MyEntityExistsException, MyConstraintViolationException {
        Parcel parcel = parcelBean.find(parcel_id);
        if(parcel == null){
            throw new MyEntityNotFoundException("Parcel with id " + parcel_id + " not found.");
        }

        boolean numberExists = parcel.getVolumes().stream().anyMatch(v -> v.getNumber() == number);
        if (numberExists) {
            throw new MyEntityExistsException("Volume with number " + number + " already exists in parcel " + parcel_id + ".");
        }

        if(products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Volume must contain at least one product.");
        }

        for (ProductDTO p : products) {
            if (entityManager.find(Product.class, p.getId()) == null) {
                throw new MyEntityNotFoundException("Product with id " + p.getId() + " not found.");
            }
        }

        if (sensors != null) {
            for (SensorDTO s : sensors) {
                Sensor sensor = entityManager.find(Sensor.class, s.getId());
                if (sensor == null) {
                    throw new MyEntityNotFoundException("Sensor with id " + s.getId() + " not found.");
                }
                if (sensor.getVolume() != null) {
                    throw new MyEntityExistsException("Sensor with id " + s.getId() + " is already assigned to volume " + sensor.getVolume().getId() + ".");
                }
            }
        }

        Volume volume;
        try {
            volume = new Volume(packaging_type, number, status);
            parcel.addVolume(volume);
            entityManager.persist(volume);

            for (ProductDTO p : products) {
                Product product = entityManager.find(Product.class, p.getId());
                volume.addProduct(product);
            }

            if (sensors != null) {
                for (SensorDTO s : sensors) {
                    Sensor sensor = entityManager.find(Sensor.class, s.getId());
                    sensor.setStatus(true);
                    volume.addSensor(sensor);
                }
            }

            entityManager.flush();
        } catch (ConstraintViolationException e) {
            throw new MyConstraintViolationException(e);
        }

        String timestamp = LocalDateTime.now().format(TIMESTAMP_FMT);
        for (Sensor sensor : volume.getSensors()) {
            String initialValue = getInitialReading(sensor.getType());
            measurementBean.create(sensor.getId(), initialValue, timestamp);
        }
    }

    private String getInitialReading(String type) {
        if (type == null) {
            return String.format(Locale.UK, "%.1f", Math.random() * 100);
        }

        switch (type.toLowerCase()) {
            case "temperatura":
                return String.format(Locale.UK, "%.1f ºC", -20 + Math.random() * 25);
            case "gps":
                double lat = 39.7 + (Math.random() - 0.5) * 0.1;
                double lng = -8.8 + (Math.random() - 0.5) * 0.1;
                return String.format(Locale.UK, "%.4f, %.4f", lat, lng);
            case "aceleracao":
                return (int) Math.floor(5 + Math.random() * 25) + " g";
            default:
                return String.format(Locale.UK, "%.1f", Math.random() * 100);
        }
    }

    public Volume updateStatus(int id, String newStatus) throws MyEntityNotFoundException {
        Volume volume = find(id);
        if (volume == null) {
            throw new MyEntityNotFoundException("Volume with id " + id + " not found.");
        }

        volume.setStatus(newStatus);

        if (DELIVERED_STATUS.equalsIgnoreCase(newStatus)) {
            for (Sensor sensor : volume.getSensors()) {
                sensor.setStatus(false);
            }
        }

        recalculateParcelStatus(volume.getParcel());
        return volume;
    }

    private void recalculateParcelStatus(Parcel parcel) {
        List<Volume> volumes = parcel.getVolumes();
        if (volumes == null || volumes.isEmpty()) {
            return;
        }

        long deliveredCount = volumes.stream().filter(v -> DELIVERED_STATUS.equalsIgnoreCase(v.getStatus())).count();

        if (deliveredCount == volumes.size()) {
            parcel.setStatus(DELIVERED_STATUS);
        } else if (deliveredCount > 0) {
            parcel.setStatus(PARTIALLY_DELIVERED_STATUS);
        } else if (volumes.stream().anyMatch(v -> IN_DISTRIBUTION_STATUS.equalsIgnoreCase(v.getStatus()))) {
            parcel.setStatus(IN_DISTRIBUTION_STATUS);
        } else {
            parcel.setStatus(READY_STATUS);
        }
    }

    public Volume find(int id) throws MyEntityNotFoundException {
        var volume = entityManager.find(Volume.class, id);
        if (volume == null) {
            throw new MyEntityNotFoundException("Volume with id " + id + " not found");
        }
        return volume;
    }

    public Volume findWithProducts(int id) throws MyEntityNotFoundException {
        Volume volume = find(id);
        volume.getProducts().size();
        volume.getAlerts().size();
        for (Sensor sensor : volume.getSensors()) {
            sensor.getMeasurements().size();
        }
        return volume;
    }
}
