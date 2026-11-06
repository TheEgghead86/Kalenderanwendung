package kalenderanwendung.controller;

import org.springframework.stereotype.Component;


@Component
public class DataBaseControl {

    public static void startDatabaseAutomatically() {
        try {
            System.out.println("Starte Docker-Container...");
            ProcessBuilder processBuilder = new ProcessBuilder("docker", "start", "KAW_Datenbank");
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("Docker-Container erfolgreich gestartet.");
            } else {
                System.out.println("Hinweis: Container konnte nicht gestartet werden.");
            }
        } catch (Exception e) {
            System.err.println("Fehler beim automatischen Starten von Docker: " + e.getMessage());
        }
    }
    void stopDatabaseDirectly() {
        try {
            System.out.println("Stoppe Docker-Container");

            ProcessBuilder processBuilder = new ProcessBuilder("docker", "stop", "KAW_Datenbank");
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("Docker-Container wurde erfolgreich gestoppt.");
            } else {
                System.out.println("Docker-Container konnte nicht gestoppt werden (Exit Code: " + exitCode + ").");
            }

        } catch (Exception e) {
            System.err.println("Fehler beim Stoppen von Docker: " + e.getMessage());
        }
    }

}
