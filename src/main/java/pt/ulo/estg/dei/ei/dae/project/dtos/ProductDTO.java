package pt.ulo.estg.dei.ei.dae.project.dtos;

import pt.ulo.estg.dei.ei.dae.project.entities.Product;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

public class ProductDTO implements Serializable {

    private String name;

    private int quantity;

    public ProductDTO() {
    }

    public ProductDTO(String name, int quantity) {
        this.name = name;
        this.quantity = quantity;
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
