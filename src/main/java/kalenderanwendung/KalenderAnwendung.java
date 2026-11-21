package kalenderanwendung;

import kalenderanwendung.controller.CliController;
import kalenderanwendung.controller.DataBaseControl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
@EnableScheduling
public class KalenderAnwendung implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(KalenderAnwendung.class);

    private final CliController cliController;
    private final ConfigurableApplicationContext context;

    public KalenderAnwendung(CliController cliController, ConfigurableApplicationContext context) {
        this.cliController = cliController;
        this.context = context;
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

        SpringApplication.run(KalenderAnwendung.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Starte CLI-Controller...");
        cliController.start();
        log.info("CLI-Controller beendet. Fahre Spring-Kontext herunter...");

        int exitCode = SpringApplication.exit(context, () -> 0);
        log.info("Anwendung wird mit Exit-Code {} beendet.", exitCode);
return;
    }
}