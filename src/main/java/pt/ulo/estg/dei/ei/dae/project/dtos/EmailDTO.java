package pt.ulo.estg.dei.ei.dae.project.dtos;

import java.io.Serializable;

public class EmailDTO implements Serializable {

    String subject, body;

    public EmailDTO() {
    }

    public EmailDTO(String subject, String body) {
        this.subject = subject;
        this.body = body;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
