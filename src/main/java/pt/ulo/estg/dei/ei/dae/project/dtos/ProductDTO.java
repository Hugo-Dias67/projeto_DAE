package pt.ulo.estg.dei.ei.dae.project.dtos;

import pt.ulo.estg.dei.ei.dae.project.entities.Product;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

public class ProductDTO implements Serializable {

    private int id;

    private String name;

    private int quantity;

    public ProductDTO() {
    }

    public ProductDTO(int id, String name, int quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Converts an entity Product to a DTO Product class
    public static ProductDTO from(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getQuantity()
        );
    }
    // converts an entire list of entities into a list of DTOs
    public static List<ProductDTO> from(List<Product> products) {
        return products.stream()
                .map(ProductDTO::from)
                .collect(Collectors.toList());
    }
}
