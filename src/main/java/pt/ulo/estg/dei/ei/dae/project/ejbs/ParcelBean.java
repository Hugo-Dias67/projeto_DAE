package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class ParcelBean {

    @PersistenceContext
    private EntityManager entityManager;
}
