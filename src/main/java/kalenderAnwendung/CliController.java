package kalenderAnwendung;
import kalenderAnwendung.domaenen.user.UserService;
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
            Scanner scanner = new Scanner(System.in);

            System.out.println("Kalender Anwendung");
            System.out.println("1. Neuer Nutzer");
            System.out.println("2. Login");

            String input = scanner.nextLine();

            if (input.equals("1")) {
                System.out.println("Vorname: ");
                String name = scanner.nextLine();

                System.out.println("Nachname: ");
                String lastName = scanner.nextLine();

                System.out.println("Email: ");
                String email = scanner.nextLine();

                userService.erstelleUserMitKalender(name, lastName, email);
            }

            String username = userInterface.userChoice(scanner);
            boolean running = true;

            while (running) {
                userInterface.mainWindow(username);

                input = scanner.nextLine();

                switch (input) {
                    case "1" -> System.out.println("Kalender anzeigen");
                    case "2" -> {
                        userInterface.subWindowEditCalender();
                        String subInput = scanner.nextLine();
                        switch (subInput) {
                            case "1" -> System.out.println("Schnittstelle zu UC1");
                            case "2" -> System.out.println("Schnittstelle zu UC2");
                            case "3" -> System.out.println("Schnittstelle zu UC3");
                            default -> System.out.println("Unegueltige Eingabe");
                        }
                    }
                    case "3" -> userInterface.userChoice(scanner);
                    case "4" -> {
                        System.out.println("Anwendung wird beendet...");
                        dataBaseControl.stopDatabaseDirectly();
                        running = false;
                        System.exit(0);
                    }
                    default -> System.out.println("Unegueltige Eingabe");
                }
            }
        }
    }
