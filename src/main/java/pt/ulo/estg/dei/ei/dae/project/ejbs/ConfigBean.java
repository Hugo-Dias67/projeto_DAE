package pt.ulo.estg.dei.ei.dae.project.ejbs;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import pt.ulo.estg.dei.ei.dae.project.dtos.ProductDTO;
import pt.ulo.estg.dei.ei.dae.project.dtos.SensorDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

@Singleton
@Startup
public class ConfigBean {

    @EJB
    private ClientBean clientBean;

    @EJB
    private ManagerBean managerBean;

    @EJB
    private ParcelBean parcelBean;

    @EJB
    private SensorBean sensorBean;

    @EJB
    private VolumeBean volumeBean;

    @EJB
    private ProductBean productBean;

    @EJB
    private MeasurementBean measurementBean;

    @EJB
    private AlertBean alertBean;

    private static final Logger logger = Logger.getLogger("ejbs.ConfigBean");

    @PostConstruct
    public void init() {
        try {
            // Utilizadores
            managerBean.create("admin", "password123", "Gestor Operacional", "admin@ulo.pt");
            clientBean.create("maria", "teste123", "Maria Silva", "2242059@ulo.pt");
            clientBean.create("pedro", "teste123", "Pedro Dias", "pedro@mail.pt");

            // Produtos
            productBean.create("Gelado de Morango XPTO", 12);
            productBean.create("Televisão Modelo ABC", 15);
            productBean.create("Wiska", 10);
            productBean.create("Gato FIFA", 11);

            // Sensores
            sensorBean.create("sen_temp_000", "temperatura", true);
            sensorBean.create("sen_gps_001", "gps", true);
            sensorBean.create("sen_ace_001", "aceleracao", true);
            sensorBean.create("sen_temp_001", "temperatura", true);
            sensorBean.create("sen_gps_002", "gps", true);
            sensorBean.create("sen_ace_002", "aceleracao", true);
            sensorBean.create("sen_ace_003", "aceleracao", true);

            // Encomenda 1 (Maria - entregue, sensor desativado automaticamente)
            parcelBean.create("em distribuição", "2026-10-12", "maria");
            volumeBean.create(
                    1,
                    "Isotérmica",
                    1,
                    "em distribuição",
                    List.of(new ProductDTO(1, null, 0)),
                    List.of(new SensorDTO("sen_temp_000", "temperatura", true, 0, 0))
            );
            measurementBean.create("sen_temp_000", "-18.0 ºC", LocalDateTime.now().minusHours(5).toString());
            volumeBean.updateStatus(1, VolumeBean.DELIVERED_STATUS);

            // Encomenda 2 (Maria - em distribuição, 2 volumes, com alerta de impacto)
            parcelBean.create("em distribuição", "2026-10-10", "maria");

            // Volume 2: Televisão ABC com GPS, aceleração e alerta de impacto
            volumeBean.create(
                    2,
                    "Própria",
                    1,
                    "em distribuição",
                    List.of(new ProductDTO(2, null, 0)),
                    List.of(
                            new SensorDTO("sen_gps_001", "gps", true, 0, 0),
                            new SensorDTO("sen_ace_001", "aceleracao", true, 0, 0)
                    )
            );
            measurementBean.create("sen_gps_001", "39.7344, -8.8210", LocalDateTime.now().minusMinutes(10).toString());
            alertBean.create(2, "sen_ace_001","20 g");

            // Volume 3: Gelados em caixa isotérmica (reutiliza o produto 1)
            volumeBean.create(
                    2,
                    "Isotérmica",
                    2,
                    "em distribuição",
                    List.of(new ProductDTO(1, null, 0)),
                    List.of(new SensorDTO("sen_temp_001", "temperatura", true, 0, 0))
            );
            measurementBean.create("sen_temp_001", "-18.2 ºC", LocalDateTime.now().minusMinutes(5).toString());

            // Encomenda 3 (Pedro - pronto para expedir)
            parcelBean.create("pronto para expedir", "2026-10-14", "pedro");
            volumeBean.create(
                    3,
                    "Própria",
                    1,
                    "em distribuição",
                    List.of(
                            new ProductDTO(3, null, 0),
                            new ProductDTO(4, null, 0)
                    ),
                    List.of(
                            new SensorDTO("sen_gps_002", "gps", true, 0, 0),
                            new SensorDTO("sen_ace_002", "aceleracao", true, 0, 0)
                    )
            );
        } catch (Exception e) {
            logger.severe("Failed to populate database: " + e.getMessage());
        }
    }
}