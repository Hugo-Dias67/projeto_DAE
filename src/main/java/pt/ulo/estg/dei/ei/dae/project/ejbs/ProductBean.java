package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.entities.*;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;

import java.util.List;

@Stateless
public class ProductBean {

    @PersistenceContext
    private EntityManager entityManager;

    public void create(int id, String name, int quantity) throws MyEntityExistsException, MyConstraintViolationException {
        if(entityManager.find(Product.class, id) != null) {
            throw new MyEntityExistsException("Product with id " + id + " already exists.");
        }

        try {
            var product = new Product(id, name, quantity);
            entityManager.persist(product);
            entityManager.flush();
        } catch (ConstraintViolationException e) {
            throw new MyConstraintViolationException(e);
        }
    }

    public List<Product> findAll() {
        // "getAllProducts" is resolved into the correct JPQL statement.
        return entityManager.createNamedQuery(
                "getAllProducts",
                Product.class
        ).getResultList();
    }

    public Product find(int id) throws MyEntityNotFoundException {
        var product = entityManager.find(Product.class, id);
        if (product == null) {
            throw new MyEntityNotFoundException("Product with id " + id + " not found");
        }
        return product;
    }
}
