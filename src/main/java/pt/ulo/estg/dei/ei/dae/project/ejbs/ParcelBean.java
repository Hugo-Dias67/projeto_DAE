package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.dtos.VolumeDTO;
import pt.ulo.estg.dei.ei.dae.project.entities.Client;
import pt.ulo.estg.dei.ei.dae.project.entities.Parcel;
import pt.ulo.estg.dei.ei.dae.project.entities.Sensor;
import pt.ulo.estg.dei.ei.dae.project.entities.Volume;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyBusinessRuleViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;

import java.time.LocalDate;
import java.util.List;

@Stateless
public class ParcelBean {

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private ClientBean clientBean;

    @EJB
    private VolumeBean volumeBean;

    public Parcel create(String status, String expeditionDate, String client_username, List<VolumeDTO> volumes) throws MyBusinessRuleViolationException, MyEntityExistsException, MyEntityNotFoundException, MyConstraintViolationException {
        Client client = clientBean.find(client_username);
        if(client == null){
            throw new MyEntityNotFoundException("Client with username " + client_username + " not found.");
        }

        try {
            var parcel = new Parcel(status, expeditionDate, client);
            client.addParcel(parcel);
            entityManager.persist(parcel);
            entityManager.flush();

            if (volumes != null && !volumes.isEmpty()) {
                for (VolumeDTO v : volumes) {
                    volumeBean.create(
                            parcel.getId(),
                            v.getPackagingType(),
                            v.getNumber(),
                            v.getStatus(),
                            v.getProducts(),
                            v.getSensors()
                    );
                }
            }
            return parcel;
        } catch (ConstraintViolationException e) {
            throw new MyConstraintViolationException(e);
        }
    }

    public void updateStatus(int id, String status) throws MyEntityNotFoundException {
        Parcel parcel = find(id);
        if (parcel == null) {
            throw new MyEntityNotFoundException("Parcel with id " + id + " not found.");
        }

        parcel.setStatus(status);
    }

    public List<Parcel> findAll() {
        // "getAllParcels" is resolved into the correct JPQL statement.
        List<Parcel> parcels = entityManager.createNamedQuery(
                "getAllParcels",
                Parcel.class
        ).getResultList();

        for (Parcel parcel : parcels) {
            for (Volume volume : parcel.getVolumes()) {
                volume.getAlerts().size();
            }
        }

        return parcels;
    }

    public List<Parcel> findByClient(String username) {
        List<Parcel> parcels = entityManager.createNamedQuery(
                        "findByClient",
                        Parcel.class
                ).setParameter("username", username)
                .getResultList();

        for (Parcel parcel : parcels) {
            for (Volume volume : parcel.getVolumes()) {
                volume.getAlerts().size();
            }
        }

        return parcels;
    }

    public Parcel find(int id) throws MyEntityNotFoundException {
        var parcel = entityManager.find(Parcel.class, id);
        if (parcel == null) {
            throw new MyEntityNotFoundException("Parcel with id " + id + " not found");
        }
        return parcel;
    }

    public Parcel findWithVolumes(int id) throws MyEntityNotFoundException {
        Parcel parcel = find(id);
        for (Volume volume : parcel.getVolumes()) {
            volume.getAlerts().size();
            volume.getProducts().size();
        }
        return parcel;
    }

    public List<Sensor> findSensorsByParcel(int parcel_id) {
        List<Sensor> sensors = entityManager.createNamedQuery(
                        "getAllSensorsByParcel",
                        Sensor.class
                ).setParameter("parcelId", parcel_id)
                .getResultList();

        for (Sensor sensor : sensors) {
            sensor.getMeasurements().size();
        }

        return sensors;
    }
}
