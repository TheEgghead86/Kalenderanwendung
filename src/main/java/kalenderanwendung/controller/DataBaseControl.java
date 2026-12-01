package kalenderanwendung.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@SuppressWarnings("PMD.GuardLogStatement")
public final class DataBaseControl {

    private DataBaseControl(){

    }

    private static final Logger logger = LoggerFactory.getLogger(DataBaseControl.class);

    public static void startDatabaseAutomatically() {
        try {
            logger.info("Starting database automatically...");

            ProcessBuilder processBuilder = new ProcessBuilder("docker", "compose", "up", "-d", "--wait", "postgres-db");
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                logger.info("Docker-Compose-Container erfolgreich gestartet/bereit.");
            } else {
                logger.warn("Hinweis: Konnte Docker Compose nicht starten (Exit Code: {}).", exitCode);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Unterbrochen beim Ausführen von Docker Compose: {}", e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Fehler beim Ausführen von Docker Compose: {}", e.getMessage(), e);
        }
    }
}