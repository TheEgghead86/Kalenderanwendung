package kalenderanwendung.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@Component
@SuppressWarnings("PMD.GuardLogStatement")
public class DataBaseControl {

    private static final Logger logger = LoggerFactory.getLogger(DataBaseControl.class);

    public static void startDatabaseAutomatically() {
        try {
            logger.info("Starting database automatically...");

            ProcessBuilder processBuilder = new ProcessBuilder("docker", "compose", "up", "-d");
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                logger.info("Docker-Compose-Container erfolgreich gestartet/bereit.");
            } else {
                logger.warn("Hinweis: Konnte Docker Compose nicht starten.");
            }
        } catch (Exception e) {
            logger.error("Fehler beim Ausführen von Docker Compose: {}" ,e.getMessage());
        }
    }

    void stopDatabaseDirectly() {
        try {
            logger.info("Stoppe Docker-Container");

            ProcessBuilder processBuilder = new ProcessBuilder("docker", "stop", "KAW_Datenbank");
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                logger.info("Docker-Container wurde erfolgreich gestoppt.");
            } else {
                logger.error("Docker-Container konnte nicht gestoppt werden (Exit Code: {} ", exitCode);
            }

        } catch (Exception e) {
            logger.error("Fehler beim Stoppen von Docker: {}",e.getMessage());
        }
    }

}
