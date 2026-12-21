package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

import java.util.logging.Logger;

@Singleton
@Startup
public class ConfigBean {

    @EJB
    private ClientBean clientBean;

    private static final Logger logger = Logger.getLogger("ejbs.ConfigBean");

    @PostConstruct
    public void init() {
        try {
            clientBean.create("Tiago", "teste123", "Tiago Silva", "2242059@ulo.pt");

        } catch (Exception e) {
            logger.severe("Failed to create student: " + e.getMessage());
        }
    }
}
