package kalenderanwendung.controller;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.appointment_management.TerminCreation;
import kalenderanwendung.domaenen.termin.TerminCleanUpService;
import kalenderanwendung.ui.UserInterface;
import kalenderanwendung.domaenen.user.UserService;
import org.springframework.stereotype.Component;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import java.util.Scanner;

@Component
public class CliController {

    private final UserInterface userInterface;
    private final DataBaseControl dataBaseControl;
    private final UserService userService;
    private final TerminService terminService;
    private final KalenderRepository kalenderRepository;
    private final TerminCleanUpService terminCleanUpService;

    public CliController(UserInterface userInterface, DataBaseControl dataBaseControl, UserService userService, TerminService terminService, KalenderRepository kalenderRepository, TerminCleanUpService terminCleanUpService) {
        this.userInterface = userInterface;
        this.dataBaseControl = dataBaseControl;
        this.userService = userService;
        this.terminService = terminService;
        this.kalenderRepository = kalenderRepository;
        this.terminCleanUpService = terminCleanUpService;
    }

    public void start() {
        terminCleanUpService.cleanupDeletedAppointments();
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

            UserEntity angemeldeterBenutzer =
                    userInterface.benutzerAnmelden(scanner);

            String username = angemeldeterBenutzer.getVorname();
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
                            case "1" -> {
                                KalenderEntity kalender =
                                        kalenderRepository.findKalenderByUserId(
                                                angemeldeterBenutzer.getId());

                                if (kalender == null) {
                                    System.out.println("Für diesen Benutzer wurde kein Kalender gefunden.");
                                    break;
                                }

                                try {
                                    Termin termin = new TerminCreation().create(scanner, username);

                                    terminService.speichereTermin(kalender.getId(), termin);

                                    System.out.println("Termin wurde erfolgreich gespeichert.");
                                } catch (IllegalArgumentException e) {
                                    System.out.println(
                                            "Termin konnte nicht gespeichert werden: " + e.getMessage());
                                }
                            }
                            case "2" -> userInterface.loescheTerminAusKonsolenEingabe(scanner);
                            case "3" -> System.out.println("Schnittstelle zu UC3");
                            default -> System.out.println("Unegueltige Eingabe");
                        }
                    }
                    case "3" -> {
                        angemeldeterBenutzer = userInterface.benutzerAnmelden(scanner);
                        username = angemeldeterBenutzer.getVorname();
                    }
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