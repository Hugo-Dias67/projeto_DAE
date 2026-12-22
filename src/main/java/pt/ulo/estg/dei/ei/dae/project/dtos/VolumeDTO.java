package pt.ulo.estg.dei.ei.dae.project.dtos;

import pt.ulo.estg.dei.ei.dae.project.entities.Volume;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

public class VolumeDTO implements Serializable {

    private int id, number, parcelId;

    private String packagingType, status;

    private List<ProductDTO> products;

    private List<SensorDTO> sensors;

    private List<AlertDTO> alerts;

    public VolumeDTO() {
    }

    public VolumeDTO(int id, String packagingType, int number, String status, int parcelId) {
        this.id = id;
        this.packagingType = packagingType;
        this.number = number;
        this.status = status;
        this.parcelId = parcelId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getPackagingType() {
        return packagingType;
    }

    public void setPackagingType(String packagingType) {
        this.packagingType = packagingType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getParcelId() {
        return parcelId;
    }

    public void setParcelId(int parcelId) {
        this.parcelId = parcelId;
    }

    public List<ProductDTO> getProducts() {
        return products;
    }

    public void setProducts(List<ProductDTO> products) {
        this.products = products;
    }

    public List<SensorDTO> getSensors() {
        return sensors;
    }

    public void setSensors(List<SensorDTO> sensors) {
        this.sensors = sensors;
    }

    public List<AlertDTO> getAlerts() {
        return alerts;
    }

    public void setAlerts(List<AlertDTO> alerts) {
        this.alerts = alerts;
    }

    // Converts an entity Volume to a DTO Volume class
    public static VolumeDTO from(Volume volume) {
        return new VolumeDTO(
                volume.getId(),
                volume.getPackageType(),
                volume.getNumber(),
                volume.getStatus(),
                volume.getParcel().getId()
        );
    }

    // converts an entire list of entities into a list of DTOs
    public static List<VolumeDTO> from(List<Volume> volumes) {
        return volumes.stream()
                .map(VolumeDTO::from)
                .collect(Collectors.toList());
    }
}
