package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.entities.Client;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityExistsException;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;
import pt.ulo.estg.dei.ei.dae.project.security.Hasher;

import java.util.List;

@Stateless
public class ClientBean {

    @PersistenceContext
    private EntityManager entityManager;

    public void create(String username, String password, String name, String email) throws MyEntityExistsException, MyConstraintViolationException {
        if(entityManager.find(Client.class, username) != null) {
            throw new MyEntityExistsException("Client with username " + username + " already exists.");
        }

        try {
            var client = new Client(username, Hasher.hash(password), name, email);
            entityManager.persist(client);
            entityManager.flush();
        } catch (ConstraintViolationException e) {
            throw new MyConstraintViolationException(e);
        }
    }

    public List<Client> findAll() {
        // "getAllClients" is resolved into the correct JPQL statement.
        return entityManager.createNamedQuery(
                "getAllClients",
                Client.class
        ).getResultList();
    }

    public Client find(String username) throws MyEntityNotFoundException {
        var client = entityManager.find(Client.class, username);
        if (client == null) {
            throw new MyEntityNotFoundException("Client with username " + username + " not found");
        }
        return client;
    }

    public Client findWithParcels(String username) {
        var client = find(username);
        client.getParcels().size();
        return client;
    }
}
