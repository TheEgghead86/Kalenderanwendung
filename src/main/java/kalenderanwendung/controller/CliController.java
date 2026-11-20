package kalenderanwendung.controller;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.appointment_management.TerminCreation;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserService;
import kalenderanwendung.ui.UserInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class CliController {

    private static final Logger log = LoggerFactory.getLogger(CliController.class);

    private final UserInterface userInterface;
    private final DataBaseControl dataBaseControl;
    private final UserService userService;
    private final TerminService terminService;
    private final KalenderRepository kalenderRepository;

    public CliController(UserInterface userInterface,
                         DataBaseControl dataBaseControl,
                         UserService userService,
                         TerminService terminService,
                         KalenderRepository kalenderRepository) {
        this.userInterface = userInterface;
        this.dataBaseControl = dataBaseControl;
        this.userService = userService;
        this.terminService = terminService;
        this.kalenderRepository = kalenderRepository;
    }

    private void pause(Scanner scanner) {
        System.out.println();
        System.out.print("Enter drücken, um fortzufahren...");
        scanner.nextLine();
    }

    public void start() {
        try (Scanner scanner = new Scanner(System.in)) {
            log.info("CLI-Dialog gestartet");
            UserInterface.clearScreen();
            System.out.println("=== Kalender Anwendung ===");
            System.out.println();
            System.out.println("  1. Neuer Nutzer");
            System.out.println("  2. Login");
            System.out.println();
            System.out.print("Auswahl: ");

            String input = scanner.nextLine().strip();

            if ("1".equals(input)) {
                UserInterface.clearScreen();
                System.out.println("=== Neuer Nutzer ===");
                System.out.println();
                System.out.print("Vorname: ");
                String name = scanner.nextLine().strip();

                System.out.print("Nachname: ");
                String lastName = scanner.nextLine().strip();

                System.out.print("Email: ");
                String email = scanner.nextLine().strip();

                try {
                    userService.erstelleUserMitKalender(name, lastName, email);


                    log.info("Neuer Nutzer mit Kalender angelegt (E-Mail: '{}')", email);
                } catch (RuntimeException e) {
                    log.warn("Anlegen eines neuen Nutzers fehlgeschlagen (E-Mail: '{}'): {}", email, e.getMessage());
                    throw e;
                }
            }

            UserEntity angemeldeterBenutzer = userInterface.benutzerAnmelden(scanner);
            String username = angemeldeterBenutzer.getVorname();
            log.info("Benutzer angemeldet (ID={})", angemeldeterBenutzer.getId());
            boolean running = true;

            while (running) {
                UserInterface.hauptFenster(username);
                System.out.print("Auswahl: ");
                input = scanner.nextLine().strip();

                switch (input) {
                    case "1" -> {
                        log.debug("Kalenderanzeige aufgerufen für Benutzer ID={}", angemeldeterBenutzer.getId());
                        UserInterface.clearScreen();
                        System.out.println("=== Kalender anzeigen ===");
                        System.out.println();
                        System.out.println("Kalender anzeigen");
                        pause(scanner);
                    }
                    case "2" -> {
                        UserInterface.kalenderBearbeiten();
                        System.out.print("Auswahl: ");
                        String subInput = scanner.nextLine().strip();
                        switch (subInput) {
                            case "1" -> {
                                KalenderEntity kalender = kalenderRepository.findKalenderByUserId(
                                        angemeldeterBenutzer.getId()
                                );

                                if (kalender == null) {
                                    log.warn("Kein Kalender gefunden für Benutzer ID={}", angemeldeterBenutzer.getId());
                                    UserInterface.clearScreen();
                                    System.out.println("Für diesen Benutzer wurde kein Kalender gefunden.");
                                    pause(scanner);
                                    break;
                                }

                                UserInterface.clearScreen();
                                System.out.println("=== Termin erstellen ===");
                                System.out.println();
                                try {
                                    Termin termin = new TerminCreation().create(scanner, username);
                                    terminService.speichereTermin(kalender.getId(), termin);
                                    log.info("Termin gespeichert für Kalender ID={} (Benutzer ID={})",
                                            kalender.getId(), angemeldeterBenutzer.getId());
                                    System.out.println();
                                    System.out.println("Termin wurde erfolgreich gespeichert.");
                                } catch (IllegalArgumentException e) {
                                    log.warn("Termin konnte nicht gespeichert werden (Kalender ID={}): {}",
                                            kalender.getId(), e.getMessage());
                                    System.out.println();
                                    System.out.println("Termin konnte nicht gespeichert werden: " + e.getMessage());
                                }
                                pause(scanner);
                            }
                            case "2" -> {
                                log.debug("Menüpunkt 'Termin löschen' (UC2) aufgerufen");
                                UserInterface.clearScreen();
                                System.out.println("Schnittstelle zu UC2");
                                pause(scanner);
                            }
                            case "3" -> {
                                log.debug("Menüpunkt 'Termin anpassen' (UC3) aufgerufen");
                                UserInterface.clearScreen();
                                System.out.println("Schnittstelle zu UC3");
                                pause(scanner);
                            }
                            default -> {
                                log.debug("Ungültige Untermenü-Eingabe '{}'", subInput);
                                UserInterface.clearScreen();
                                System.out.println("Ungültige Eingabe");
                                pause(scanner);
                            }
                        }
                    }
                    case "3" -> {
                        log.info("Logout für Benutzer ID={}", angemeldeterBenutzer.getId());
                        angemeldeterBenutzer = userInterface.benutzerAnmelden(scanner);
                        username = angemeldeterBenutzer.getVorname();
                        log.info("Neuer Benutzer angemeldet (ID={})", angemeldeterBenutzer.getId());
                    }
                    case "4" -> {
                        log.info("Beenden über Menü gewählt (Benutzer ID={})", angemeldeterBenutzer.getId());
                        UserInterface.clearScreen();
                        System.out.println("Anwendung wird beendet...");
                        dataBaseControl.stopDatabaseDirectly();
                        running = false;
                    }
                    default -> {
                        log.debug("Ungültige Hauptmenü-Eingabe '{}'", input);
                        UserInterface.clearScreen();
                        System.out.println("Ungültige Eingabe");
                        pause(scanner);
                    }
                }
            }
        }
    }
}