package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Date;
import java.util.logging.Logger;

@Stateless
public class EmailBean {
    private static final Logger logger = Logger.getLogger(EmailBean.class.getName());

    @Resource(name = "java:/jboss/mail/fakeSMTP")
    private Session mailSession;
    public void send(String to, String subject, String text) {
        Thread emailJob = new Thread(() -> {
            MimeMessage message = new MimeMessage(mailSession);
            Date timestamp = new Date();
            try {
                String from = System.getenv("SMTP_USER");
                if (from != null && !from.isBlank()) {
                    message.setFrom(new InternetAddress(from.trim()));
                } else {
                    message.setFrom(new InternetAddress("noreply@ulo.pt"));
                }

                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
                message.setSubject(subject, "UTF-8");
                message.setText(text, "UTF-8");
                message.setSentDate(timestamp);
                Transport.send(message);
                logger.info("E-mail enviado para " + to + " | Assunto: " + subject);
            } catch (MessagingException e) {
                logger.severe("Erro ao enviar e-mail para " + to + ": " + e.getMessage());
            }
        });
        emailJob.start();
    }
}
