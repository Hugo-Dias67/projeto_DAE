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

    @EJB
    private ParcelBean parcelBean;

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

    /*
    public void associateClientInParcel(String teacher_username, long subject_code) throws MyEntityNotFoundException {
        Teacher teacher = find(teacher_username);
        if(teacher == null) {
            throw new MyEntityNotFoundException("Teacher with username " + teacher_username + " not found.");
        }
        Subject subject = subjectBean.find(subject_code);
        if(subject == null) {
            throw new MyEntityNotFoundException("Subject with code " + subject_code + " not found.");
        }

        for (Subject s : teacher.getSubjects()) {
            if (s.getCode() == subject_code) {
                throw new IllegalStateException(teacher_username + " is already associated in the " + subject.getName() + " subject.");
            }
        }

        teacher.addSubject(subject);
        subject.addTeacher(teacher);
    }

    public void dissociateTeacherInSubject(String teacher_username, long subject_code) throws MyEntityNotFoundException {
        Subject subject = subjectBean.find(subject_code);

        if (subject == null) {
            throw new MyEntityNotFoundException("Subject with code " + subject_code + " not found.");
        }


        Teacher teacher = findWithSubjects(teacher_username);
        if (teacher == null) {
            throw new MyEntityNotFoundException("Teacher with username " + teacher_username + " not found.");
        }

        if (!teacher.getSubjects().contains(subject)) {
            throw new IllegalStateException("Teacher " + teacher_username + " is not associated with subject " + subject_code + ".");
        }

        teacher.removeSubject(subject);
        subject.removeTeacher(teacher);
    }*/

    public Client find(String username) throws MyEntityNotFoundException {
        var client = entityManager.find(Client.class, username);
        if (client == null) {
            throw new MyEntityNotFoundException("Client with username " + username + " not found");
        }
        return client;
    }
/*
    public Teacher findWithSubjects(String username) {
        var teacher = find(username);
        teacher.getSubjects().size();
        return teacher;
    }*/
}
