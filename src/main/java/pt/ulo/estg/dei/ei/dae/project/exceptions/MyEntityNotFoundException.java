package pt.ulo.estg.dei.ei.dae.project.exceptions;

import jakarta.ws.rs.NotFoundException;

public class MyEntityNotFoundException extends NotFoundException {

    public MyEntityNotFoundException(String message) {
        super(message);
    }
}
