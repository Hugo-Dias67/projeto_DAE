package pt.ulo.estg.dei.ei.dae.project.exceptions;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import java.util.stream.Collectors;

public class MyConstraintViolationException extends Exception {

    public MyConstraintViolationException(ConstraintViolationException e) {
        super(getMessages(e));
    }
    private static String getMessages(ConstraintViolationException e) {
        return e.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
    }
}
