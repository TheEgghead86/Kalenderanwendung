package kalenderAnwendung;

import KAW_11.UC1.Termin;
import KAW_11.UC1.UC1;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Scanner;

import static kalenderAnwendung.DataBaseControl.startDatabaseAutomatically;


@SpringBootApplication
public class KalenderAnwendung implements CommandLineRunner {

    private final UserInterface userInterface;
    private final DataBaseControl dataBaseControl;

    public KalenderAnwendung(UserInterface userInterface, DataBaseControl dataBaseControl) {
        this.userInterface = userInterface;
        this.dataBaseControl = dataBaseControl;
    }
    public static void main(String[] args) {
        startDatabaseAutomatically();
        SpringApplication.run(KalenderAnwendung.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String username = userInterface.userChoice(scanner);
        boolean running = true;

        while (running) {
            userInterface.mainWindow(username);

            String input = scanner.nextLine();

            if (input.equals("1")) {
                System.out.println("Kalender anezeigen");

            } else if (input.equals("2")) {
                userInterface.subWindowEditCalender();

                String subInput = scanner.nextLine();
                switch (subInput) {
                    case "1" -> {
                        UC1 uc1 = new UC1();
                        Termin termin = uc1.erstellen(scanner, username);
                        System.out.println("Terminobjekt erstellt: " + termin.getTitel());
                    }
                    case "2" -> System.out.println("Schnittstelle zu UC2");
                    case "3" -> System.out.println("Schnittstelle zu UC3");
                    default -> System.out.println("Unegueltige Eingabe");
                }
            } else if (input.equals("3")) {
                userInterface.userChoice(scanner);

            } else if (input.equals("4")) {
                System.out.println("Anwendung wird beendet...");
                dataBaseControl.stopDatabaseDirectly();
                running = false;
                System.exit(0);
            }
        }
    }
}