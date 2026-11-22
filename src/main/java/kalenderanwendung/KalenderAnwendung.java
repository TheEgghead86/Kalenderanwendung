
package kalenderanwendung;

import kalenderanwendung.controller.CliController;
import kalenderanwendung.controller.DataBaseControl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class KalenderAnwendung implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(KalenderAnwendung.class);

    private final CliController cliController;

    public KalenderAnwendung(CliController cliController) {
        this.cliController = cliController;
    }



    public static void main(String[] args) {
        boolean dockerManaged = Boolean.parseBoolean(
                System.getenv().getOrDefault("DOCKER_MANAGED", "false")
        );

        log.info("Starte KalenderAnwendung (DOCKER_MANAGED={})", dockerManaged);

        if (!dockerManaged) {
            log.debug("DOCKER_MANAGED ist false – starte Datenbank automatisch.");
            DataBaseControl.startDatabaseAutomatically();
        } else {
            log.debug("DOCKER_MANAGED ist true – Datenbank wird extern verwaltet.");
        }

        try (ConfigurableApplicationContext context =
                     SpringApplication.run(KalenderAnwendung.class, args)) {
            String contextId = context.getId();
            log.info("CLI beendet. Spring-Kontext '{}' wird geschlossen.",
                    contextId);
        }

        log.info("Kalenderanwendung wurde vollständig beendet.");
    }



    @Override
    public void run(String... args) {
        log.info("Starte CLI-Controller...");

        cliController.start();

        log.info("CLI-Controller beendet.");
    }
}
