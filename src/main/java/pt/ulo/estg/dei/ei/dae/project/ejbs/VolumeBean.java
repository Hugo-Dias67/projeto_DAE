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
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;

import java.util.ArrayList;
import java.util.List;

@Stateless
public class VolumeBean {

    public static final String DELIVERED_STATUS = "entregue ao cliente";

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private ParcelBean parcelBean;

    public void create(int parcel_id, String packaging_type, int number, String status, List<ProductDTO> products, List<SensorDTO> sensors) throws MyEntityNotFoundException, MyEntityExistsException, MyConstraintViolationException {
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

        if (products != null) {
            for (ProductDTO p : products) {
                if (entityManager.find(Product.class, p.getId()) == null) {
                    throw new MyEntityNotFoundException("Product with id " + p.getId() + " not found.");
                }
            }
        }

        if (sensors != null) {
            for (SensorDTO s : sensors) {
                Sensor sensor = entityManager.find(Sensor.class, s.getId());
                if (sensor == null) {
                    throw new MyEntityNotFoundException("Sensor with id " + s.getId() + " not found.");
                }
                if (sensor.getVolume() != null) {
                    throw new MyEntityExistsException(
                            "Sensor with id " + s.getId() + " is already assigned to volume " + sensor.getVolume().getId() + "."
                    );
                }
            }
        }

        try {
            var volume = new Volume(packaging_type, number, status);
            parcel.addVolume(volume);
            entityManager.persist(volume);

            if (products != null) {
                for (ProductDTO p : products) {
                    Product product = entityManager.find(Product.class, p.getId());
                    volume.addProduct(product);
                }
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
    }

    public Volume updateStatus(int id, String newStatus) throws MyEntityNotFoundException {
        Volume volume = find(id);
        if (volume == null) {
            throw new MyEntityNotFoundException("Volume with id " + id + " not found.");
        }
        Parcel parcel = volume.getParcel();

        volume.setStatus(newStatus);

        if (DELIVERED_STATUS.equalsIgnoreCase(newStatus)) {
            for (Sensor sensor : volume.getSensors()) {
                sensor.setStatus(false);
            }

            boolean allDelivered = parcel.getVolumes().stream().allMatch(v -> DELIVERED_STATUS.equalsIgnoreCase(v.getStatus()));
            if (allDelivered) {
                parcel.setStatus(DELIVERED_STATUS);
            }
        } else {
            parcel.setStatus(newStatus);
        }

        return volume;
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
