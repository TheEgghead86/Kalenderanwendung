package kalenderanwendung;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

@SpringBootApplication
@SuppressWarnings("PMD.SystemPrintln")
public class KalenderAnwendung implements CommandLineRunner {

    private final UserInterface userInterface;
    private final DataBaseControl dataBaseControl;

    public KalenderAnwendung(UserInterface userInterface, DataBaseControl dataBaseControl) {
        this.userInterface = userInterface;
        this.dataBaseControl = dataBaseControl;
    }
    public static void main(String[] args) {
        DataBaseControl.startDatabaseAutomatically();
        SpringApplication.run(KalenderAnwendung.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            String username = userInterface.userChoice(scanner);
            boolean running = true;

            while (running) {
                userInterface.mainWindow(username);

                String input = scanner.nextLine();

                if ("1".equals(input)) {
                    System.out.println("Kalender anezeigen");

                } else if ("2".equals(input)) {
                    userInterface.subWindowEditCalender();

                    String subInput = scanner.nextLine();
                    switch (subInput) {
                        case "1" -> System.out.println("Schnittstelle zu UC1");
                        case "2" -> System.out.println("Schnittstelle zu UC2");
                        case "3" -> System.out.println("Schnittstelle zu UC3");
                        default -> System.out.println("Unegueltige Eingabe");
                    }
                } else if ("4".equals(input)) {
                    userInterface.userChoice(scanner);

                } else if ("5".equals(input)) {
                    System.out.println("Anwendung wird beendet...");
                    dataBaseControl.stopDatabaseDirectly();
                    running = false;
                    System.exit(0);
                }
            }
        }
    }
}