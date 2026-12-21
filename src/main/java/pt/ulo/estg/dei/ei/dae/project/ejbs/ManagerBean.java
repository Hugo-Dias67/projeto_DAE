package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.entities.Client;
import pt.ulo.estg.dei.ei.dae.project.entities.Manager;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;
import pt.ulo.estg.dei.ei.dae.project.security.Hasher;

import java.util.List;

@Stateless
public class ManagerBean {

    @PersistenceContext
    private EntityManager entityManager;

    public void create(String username, String password, String name, String email) throws MyEntityExistsException, MyConstraintViolationException {
        if(entityManager.find(Manager.class, username) != null) {
            throw new MyEntityExistsException("Manager with username " + username + " already exists.");
        }

        try {
            var manager = new Manager(username, Hasher.hash(password), name, email);
            entityManager.persist(manager);
            entityManager.flush();
        } catch (ConstraintViolationException e) {
            throw new MyConstraintViolationException(e);
        }
    }

    public List<Manager> findAll() {
        // "getAllManagers" is resolved into the correct JPQL statement.
        return entityManager.createNamedQuery(
                "getAllManagers",
                Manager.class
        ).getResultList();
    }

    public Manager find(String username) throws MyEntityNotFoundException {
        var manager = entityManager.find(Manager.class, username);
        if (manager == null) {
            throw new MyEntityNotFoundException("Manager with username " + username + " not found");
        }
        return manager;
    }
}
