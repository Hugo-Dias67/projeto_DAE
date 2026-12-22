package pt.ulo.estg.dei.ei.dae.project.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

@Entity
@NamedQueries({
        @NamedQuery(
                name = "getAllVolumes",
                query = "SELECT v FROM Volume v ORDER BY v.id" // JPQL
        )
})
public class Volume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    private String packageType;

    private int number;

    private String status;

    @ManyToOne
    @JoinColumn(name = "parcel_id")
    @NotNull
    private Parcel parcel;

    @ManyToMany
    @JoinTable(
            name = "volume_product",
            joinColumns = @JoinColumn(
                    name = "volume_id",
                    referencedColumnName = "id"
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "product_id",
                    referencedColumnName = "id"
            )
    )
    private List<Product> products = new ArrayList<>();

    @OneToMany(mappedBy = "volume")
    private List<Sensor> sensors = new ArrayList<>();

    @OneToMany(mappedBy = "volume")
    private List<Alert> alerts = new ArrayList<>();

    public Volume() {
    }

    public Volume(String packageType, int number, String status) {
        this.packageType = packageType;
        this.number = number;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPackageType() {
        return packageType;
    }

    public void setPackageType(String packageType) {
        this.packageType = packageType;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Parcel getParcel() {
        return parcel;
    }

    public void setParcel(Parcel parcel) {
        this.parcel = parcel;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public List<Sensor> getSensors() {
        return sensors;
    }

    public void setSensors(List<Sensor> sensors) {
        this.sensors = sensors;
    }

    public List<Alert> getAlerts() {
        return alerts;
    }

    public void setAlerts(List<Alert> alerts) {
        this.alerts = alerts;
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public void addSensor(Sensor sensor) {
        sensors.add(sensor);
        sensor.setVolume(this);
    }

    public void addAlert(Alert alert) {
        alerts.add(alert);
        alert.setVolume(this);
    }
}
