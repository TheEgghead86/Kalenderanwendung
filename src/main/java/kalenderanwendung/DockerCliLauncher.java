package kalenderanwendung;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("PMD.GuardLogStatement")
public final class DockerCliLauncher {

    private static final Logger log = LoggerFactory.getLogger(DockerCliLauncher.class);

    private DockerCliLauncher() {
    }

    public static void main(String[] args) throws Exception {
        Path projectDir = Paths.get("").toAbsolutePath();
        Path logFile = projectDir.resolve("logs").resolve("kalender-app.log");
        AtomicBoolean stackHeruntergefahren = new AtomicBoolean(false);
        log.info("DockerCliLauncher gestartet in '{}'", projectDir);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (stackHeruntergefahren.compareAndSet(false, true)) {
                try {
                    log.info("Shutdown-Hook ausgelöst: Fahre Docker-Compose-Stack herunter...");
                    runProcess(projectDir, List.of("docker", "compose", "down"));
                    log.info("Docker-Compose-Stack über Shutdown-Hook beendet.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    log.warn("Fehler im Shutdown-Hook beim Herunterfahren: {}", e.getMessage());
                }
            }
        }, "docker-compose-shutdown-hook"));

        boolean openLogWindow = false;
        List<String> cliArgs = new ArrayList<>();
        for (String arg : args) {
            if ("--logs-window".equals(arg)) {
                openLogWindow = true;
            } else {
                cliArgs.add(arg);
            }
        }

        try {
            log.info("Starte Datenbank-Service postgres-db...");
            runProcess(projectDir, List.of("docker", "compose", "up", "-d", "--wait", "postgres-db"));

            if (openLogWindow) {
                Files.createDirectories(logFile.getParent());
                if (Files.notExists(logFile)) {
                    Files.createFile(logFile);
                }
                log.info("Öffne externes Log-Fenster für '{}'", logFile);
                openLogWindow(projectDir, logFile);
            }

            List<String> cliCommand = new ArrayList<>(
                    List.of("docker", "compose", "run", "--build", "--rm", "cli")
            );
            cliCommand.addAll(cliArgs);
            log.info("Starte CLI-Container mit Argumenten: {}", cliArgs);
            runProcess(projectDir, cliCommand);
        } catch (Exception e) {
            log.error("Fehler während der Ausführung im DockerCliLauncher: {}", e.getMessage(), e);
            throw e;
        } finally {
            if (stackHeruntergefahren.compareAndSet(false, true)) {
                log.info("Fahre Docker-Compose-Stack herunter (docker compose down)...");
                try {
                    runProcess(projectDir, List.of("docker", "compose", "down"));
                    log.info("Docker-Compose-Stack erfolgreich beendet.");
                } catch (Exception e) {
                    log.error("Fehler beim Ausführen von 'docker compose down': {}", e.getMessage(), e);
                }
            }
        }
    }

    private static void runProcess(Path workDir, List<String> command) throws IOException, InterruptedException {
        log.debug("Führe Prozess aus: {}", String.join(" ", command));
        Process process = new ProcessBuilder(command)
                .directory(workDir.toFile())
                .inheritIO()
                .start();
        try {
            int exitCode = process.waitFor();
            log.debug("Prozess beendet mit Exit-Code {}: {}", exitCode, String.join(" ", command));
            if (exitCode != 0) {
                throw new IllegalStateException(
                        "Befehl fehlgeschlagen (Exit-Code " + exitCode + "): " + String.join(" ", command)
                );
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
            throw e;
        }
    }

    private static void openLogWindow(Path projectDir, Path logFile) throws IOException {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        List<String> cmd;

        if (os.contains("mac")) {
            String script = "cd \"" + projectDir + "\" && clear && tail -n 50 -f \"" + logFile + "\"";
            cmd = List.of(
                    "osascript", "-e",
                    "tell application \"Terminal\" to do script \"" + script.replace("\"", "\\\"") + "\""
            );
        } else if (os.contains("win")) {
            String psCmd = "Clear-Host; Get-Content '" + logFile + "' -Wait -Tail 50";
            cmd = List.of("cmd", "/c", "start", "Kalender-Logs", "powershell", "-NoExit", "-Command", psCmd);
        } else {
            String bashCmd = "clear && tail -n 50 -f '" + logFile + "'";
            cmd = List.of("x-terminal-emulator", "-e", "bash", "-lc", bashCmd);
        }
        new ProcessBuilder(cmd).start();
    }
}