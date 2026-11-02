package kalenderAnwendung;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class DataBaseControl {
    private static final Logger logger = LoggerFactory.getLogger(DataBaseControl.class);

    public static void startDatabaseAutomatically() {
        try {
            logger.info("Starte Docker-Container");
            ProcessBuilder processBuilder = new ProcessBuilder("docker", "start", "KAW_Datenbank");
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                logger.info("Docker-Container erfolgreich gestartet.");
            } else {
                logger.warn("Container konnte nicht gestartet werden.");
            }
        } catch (Exception e) {
            logger.error("Fehler beim automatischen Starten von Docker: ", e);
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
                logger.warn("Docker-Container konnte nicht gestoppt werden (Exit Code: {}).", exitCode);
            }

        } catch (Exception e) {
            logger.error("Fehler beim Stoppen von Docker: ", e);
        }
    }

}
