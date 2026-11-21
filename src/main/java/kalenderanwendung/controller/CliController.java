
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
@SuppressWarnings("PMD.GuardLogStatementJavaUtil")
public class CliController {

    private static final Logger logger =
            LoggerFactory.getLogger(CliController.class);

    private static final String UNGUELTIGE_EINGABE = "Ungültige Eingabe";

    private final UserInterface userInterface;
    private final DataBaseControl dataBaseControl;
    private final UserService userService;
    private final TerminService terminService;
    private final KalenderRepository kalenderRepository;

    public CliController(
            UserInterface userInterface,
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

    @SuppressWarnings("PMD.SystemPrintln")
    private void pause(Scanner scanner) {
        System.out.println();
        System.out.print("Enter drücken, um fortzufahren...");
        scanner.nextLine();
    }

    @SuppressWarnings("PMD.SystemPrintln")
    public void start() {

        try (Scanner scanner = new Scanner(System.in)) {

            logger.info("CLI-Dialog gestartet.");

            UserInterface.clearScreen();

            System.out.println("=== Kalender Anwendung ===");
            System.out.println();
            System.out.println("  1. Neuer Nutzer");
            System.out.println("  2. Login");
            System.out.println();

            System.out.print("Auswahl: ");

            String startInput = scanner.nextLine().strip();

            if ("1".equals(startInput)) {
                registriereNeuenNutzer(scanner);
            }

            UserEntity angemeldeterBenutzer =
                    userInterface.benutzerAnmelden(scanner);

            String username = angemeldeterBenutzer.getVorname();

            logger.info(
                    "Benutzer angemeldet (ID={}).",
                    angemeldeterBenutzer.getId()
            );

            boolean running = true;

            while (running) {

                UserInterface.hauptFenster(username);

                System.out.print("Auswahl: ");

                String input = scanner.nextLine().strip();

                running = verarbeiteHauptmenue(
                        scanner,
                        input,
                        angemeldeterBenutzer
                );

                if ("3".equals(input)) {

                    angemeldeterBenutzer =
                            userInterface.benutzerAnmelden(scanner);

                    username = angemeldeterBenutzer.getVorname();

                    logger.info(
                            "Neuer Benutzer angemeldet (ID={}).",
                            angemeldeterBenutzer.getId()
                    );
                }
            }
        }
    }



    @SuppressWarnings("PMD.SystemPrintln")
    private void registriereNeuenNutzer(Scanner scanner) {

        UserInterface.clearScreen();

        System.out.println("=== Neuer Nutzer ===");
        System.out.println();

        while (true) {

            String name = lesePflichtfeld(scanner, "Vorname: ");
            String lastName = lesePflichtfeld(scanner, "Nachname: ");
            String email = leseEmail(scanner);

            try {

                userService.erstelleUserMitKalender(
                        name,
                        lastName,
                        email
                );

                logger.info(
                        "Neuer Nutzer mit Kalender angelegt (E-Mail={}).",
                        email
                );

                System.out.println();
                System.out.println("Nutzer erfolgreich angelegt!");
                return;

            } catch (IllegalArgumentException e) {

                logger.warn(
                        "Anlegen eines neuen Nutzers fehlgeschlagen (E-Mail={}): {}",
                        email,
                        e.getMessage()
                );

                System.out.println();
                System.out.println("Registrierung fehlgeschlagen: " + e.getMessage());
                System.out.println();

                // Bei einem Fehler werden die Daten erneut abgefragt.
                System.out.println("Bitte überprüfe deine Eingaben.");
                System.out.println("Du kannst die Registrierung erneut versuchen.");
                System.out.println();
            }
        }
    }

    private String lesePflichtfeld(Scanner scanner, String beschreibung) {

        while (true) {

            System.out.print(beschreibung);
            String eingabe = scanner.nextLine().trim();

            if (eingabe.isEmpty()) {
                System.out.println("Dieses Feld darf nicht leer sein. Bitte erneut eingeben.");
                continue;
            }

            return eingabe;
        }
    }

    private String leseEmail(Scanner scanner) {

        while (true) {

            System.out.print("Email: ");
            String email = scanner.nextLine().trim();

            if (email.isEmpty()) {
                System.out.println("Die E-Mail-Adresse darf nicht leer sein.");
                continue;
            }

            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                System.out.println("Bitte gib eine gültige E-Mail-Adresse ein.");
                continue;
            }

            return email;
        }
    }

    @SuppressWarnings("PMD.SystemPrintln")
    private boolean verarbeiteHauptmenue(
            Scanner scanner,
            String input,
            UserEntity benutzer) {

        String username = benutzer.getVorname();
        Integer benutzerId = benutzer.getId();

        return switch (input) {

            case "1" -> {

                logger.debug(
                        "Kalenderanzeige aufgerufen (Benutzer ID={}).",
                        benutzerId
                );

                UserInterface.clearScreen();

                System.out.println("=== Kalender anzeigen ===");
                System.out.println();
                System.out.println("Kalender anzeigen");

                pause(scanner);

                yield true;
            }

            case "2" -> {

                bearbeiteKalender(scanner, benutzer, username);

                yield true;
            }

            case "3" -> {

                logger.info(
                        "Logout für Benutzer ID={}.",
                        benutzerId
                );

                yield true;
            }

            case "4" -> {

                logger.info(
                        "Beenden über Menü gewählt (Benutzer ID={}).",
                        benutzerId
                );

                UserInterface.clearScreen();

                System.out.println("Anwendung wird beendet...");

                dataBaseControl.stopDatabaseDirectly();

                yield false;
            }

            default -> {

                logger.debug(
                        "Ungültige Hauptmenü-Eingabe '{}'.",
                        input
                );

                UserInterface.clearScreen();

                System.out.println(UNGUELTIGE_EINGABE);

                pause(scanner);

                yield true;
            }
        };
    }

    @SuppressWarnings("PMD.SystemPrintln")
    private void bearbeiteKalender(
            Scanner scanner,
            UserEntity benutzer,
            String username) {

        UserInterface.kalenderBearbeiten();

        System.out.print("Auswahl: ");

        String subInput = scanner.nextLine().strip();

        switch (subInput) {

            case "1" ->
                    erstelleTermin(scanner, benutzer, username);

            case "2" -> {

                logger.debug("Menüpunkt 'Termin löschen' (UC2) aufgerufen.");

                userInterface.loescheTerminAusKonsolenEingabe(scanner);

                pause(scanner);
            }

            case "3" -> {

                logger.debug("Menüpunkt 'Termin anpassen' (UC3) aufgerufen.");

                UserInterface.clearScreen();

                System.out.println("Schnittstelle zu UC3");

                pause(scanner);
            }

            default -> {

                logger.debug(
                        "Ungültige Untermenü-Eingabe '{}'.",
                        subInput
                );

                UserInterface.clearScreen();

                System.out.println(UNGUELTIGE_EINGABE);

                pause(scanner);
            }
        }
    }

    @SuppressWarnings("PMD.SystemPrintln")
    private void erstelleTermin(
            Scanner scanner,
            UserEntity benutzer,
            String username) {

        Integer benutzerId = benutzer.getId();

        KalenderEntity kalender =
                kalenderRepository.findKalenderByUserId(benutzerId);

        if (kalender == null) {

            logger.warn(
                    "Kein Kalender gefunden für Benutzer ID={}.",
                    benutzerId
            );

            UserInterface.clearScreen();

            System.out.println(
                    "Für diesen Benutzer wurde kein Kalender gefunden."
            );

            pause(scanner);

            return;
        }

        Integer kalenderId = kalender.getId();

        UserInterface.clearScreen();

        System.out.println("=== Termin erstellen ===");
        System.out.println();

        try {

            Termin termin =
                    new TerminCreation().create(scanner, username);

            terminService.speichereTermin(kalenderId, termin);

            logger.info(
                    "Termin gespeichert für Kalender ID={} (Benutzer ID={}).",
                    kalenderId,
                    benutzerId
            );

            System.out.println();
            System.out.println("Termin wurde erfolgreich gespeichert.");

        } catch (IllegalArgumentException e) {

            logger.warn(
                    "Termin konnte nicht gespeichert werden (Kalender ID={}): {}",
                    kalenderId,
                    e.getMessage()
            );

            System.out.println();
            System.out.println(
                    "Termin konnte nicht gespeichert werden: " + e.getMessage()
            );
        }

        pause(scanner);
    }
}
