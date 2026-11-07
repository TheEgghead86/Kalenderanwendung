package kalenderanwendung.controller;

import kalenderanwendung.ui.UserInterface;
import kalenderanwendung.domaenen.user.UserService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class CliController {

    private final UserInterface userInterface;
    private final DataBaseControl dataBaseControl;
    private final UserService userService;

    public CliController(UserInterface userInterface,
                         DataBaseControl dataBaseControl,
                         UserService userService) {
        this.userInterface = userInterface;
        this.dataBaseControl = dataBaseControl;
        this.userService = userService;
    }

    public void start() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Kalender Anwendung");
            System.out.println("1. Neuer Nutzer");
            System.out.println("2. Login");

            String input = scanner.nextLine();

            if ("1".equals(input)) {
                System.out.println("Vorname: ");
                String name = scanner.nextLine();

                System.out.println("Nachname: ");
                String lastName = scanner.nextLine();

                System.out.println("Email: ");
                String email = scanner.nextLine();

                userService.erstelleUserMitKalender(name, lastName, email);
            }

            String username = userInterface.bentuzerAnmeldung(scanner);
            boolean running = true;

            while (running) {
                userInterface.hauptFenster(username);

                input = scanner.nextLine();

                switch (input) {
                    case "1" -> System.out.println("Kalender anzeigen");
                    case "2" -> {
                        userInterface.kalenderBearbeiten();
                        String subInput = scanner.nextLine();
                        switch (subInput) {
                            case "1" -> System.out.println("Schnittstelle zu UC1");
                            case "2" -> System.out.println("Schnittstelle zu UC2");
                            case "3" -> System.out.println("Schnittstelle zu UC3");
                            default -> System.out.println("Unegueltige Eingabe");
                        }
                    }
                    case "3" -> userInterface.bentuzerAnmeldung(scanner);
                    case "4" -> {
                        System.out.println("Anwendung wird beendet...");
                        dataBaseControl.stopDatabaseDirectly();
                        running = false;
                    }
                    default -> System.out.println("Unegueltige Eingabe");
                }
            }
        }
    }
}