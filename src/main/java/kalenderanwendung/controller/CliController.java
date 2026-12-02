
package kalenderanwendung.controller;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.termin.TerminCleanUpService;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerService;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserService;
import kalenderanwendung.exceptions.TerminUpdateException;
import kalenderanwendung.ui.MenueAnzeige;
import kalenderanwendung.ui.termin.TerminAenderung;
import kalenderanwendung.ui.termin.TerminCreation;
import kalenderanwendung.ui.termin.TerminEingabe;
import kalenderanwendung.ui.UserInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.regex.Pattern;

@Component
@SuppressWarnings({"PMD.SystemPrintln", "PMD.GuardLogStatement"})
public class CliController {

    private static final Logger logger =
            LoggerFactory.getLogger(CliController.class);

    private static final String UNGUELTIGE_EINGABE = "Ungültige Eingabe";

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserInterface userInterface;
    private final UserService userService;
    private final TerminService terminService;
    private final KalenderRepository kalenderRepository;
    private final TerminTeilnehmerService terminTeilnehmerService;
    private final TerminCreation terminCreation;
    private final TerminAenderung terminAenderung;
    private final TerminCleanUpService terminCleanUpService;

    public CliController(
            UserInterface userInterface,
            UserService userService,
            TerminService terminService,
            KalenderRepository kalenderRepository,
            TerminTeilnehmerService terminTeilnehmerService,
            TerminCreation terminCreation,
            TerminAenderung terminAenderung, TerminCleanUpService terminCleanUpService) {

        this.userInterface = userInterface;
        this.userService = userService;
        this.terminService = terminService;
        this.kalenderRepository = kalenderRepository;
        this.terminTeilnehmerService = terminTeilnehmerService;
        this.terminCreation = terminCreation;
        this.terminAenderung = terminAenderung;
        this.terminCleanUpService = terminCleanUpService;
    }

    private void pause(Scanner scanner) {
        System.out.println();
        System.out.print("Enter drücken, um fortzufahren...");
        scanner.nextLine();
    }

    public void start() {
        try (Scanner scanner = new Scanner(System.in)) {

            logger.info("CLI-Dialog gestartet.");

            terminCleanUpService.cleanupDeletedAppointments();

            MenueAnzeige.clearScreen();

            System.out.println("=== Kalender Anwendung ===");
            System.out.println();
            System.out.println("  1. Neuer Nutzer");
            System.out.println("  2. Login");
            System.out.println();

            while (true) {
                System.out.print("Auswahl: ");
                String startInput = scanner.nextLine().strip();

                if ("1".equals(startInput)) {
                    registriereNeuenNutzer(scanner);
                    break;
                }

                if ("2".equals(startInput)) {
                    break;
                }

                System.out.println("Ungültige Eingabe. Bitte 1 oder 2 eingeben.");
            }

            UserEntity angemeldeterBenutzer =
                    userInterface.benutzerAnmelden(scanner);

            logger.info(
                    "Benutzer angemeldet (ID={}).",
                    angemeldeterBenutzer.getId()
            );

            boolean running = true;

            while (running) {
                MenueAnzeige.hauptFenster(angemeldeterBenutzer.getVorname());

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

                    logger.info(
                            "Neuer Benutzer angemeldet (ID={}).",
                            angemeldeterBenutzer.getId()
                    );
                }
            }
        }
    }

    private void registriereNeuenNutzer(Scanner scanner) {

        MenueAnzeige.clearScreen();

        System.out.println("=== Neuer Nutzer ===");
        System.out.println();

        boolean registriert = false;

        while (!registriert) {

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

                registriert = true;

            } catch (IllegalArgumentException e) {

                logger.warn(
                        "Anlegen eines neuen Nutzers fehlgeschlagen (E-Mail={}): {}",
                        email,
                        e.getMessage()
                );

                System.out.println();
                System.out.println("Registrierung fehlgeschlagen: " + e.getMessage());
                System.out.println();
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

            if (!eingabe.isEmpty()) {
                return eingabe;
            }

            System.out.println("Dieses Feld darf nicht leer sein. Bitte erneut eingeben.");
        }
    }


    private String leseEmail(Scanner scanner) {
        while (true) {
            System.out.print("Email: ");

            String email = scanner.nextLine().trim();

            if (email.isEmpty()) {
                System.out.println("Die E-Mail-Adresse darf nicht leer sein.");
            } else if (!EMAIL_PATTERN.matcher(email).matches()) {
                System.out.println("Bitte gib eine gültige E-Mail-Adresse ein.");
            } else {
                return email;
            }
        }
    }


    private boolean verarbeiteHauptmenue(
            Scanner scanner,
            String input,
            UserEntity benutzer) {

        Integer benutzerId = benutzer.getId();

        return switch (input) {

            case "1" -> {

                logger.debug(
                        "Kalenderanzeige aufgerufen (Benutzer ID={}).",
                        benutzerId
                );

                MenueAnzeige.clearScreen();

                System.out.println("=== Kalender anzeigen ===");
                System.out.println();

                userInterface.zeigeTermine(
                        terminService.findeKalenderTermine(benutzerId),
                        benutzerId
                );

                pause(scanner);

                yield true;
            }

            case "2" -> {

                bearbeiteKalender(scanner, benutzer);

                yield true;
            }

            case "3" -> {

                MenueAnzeige.clearScreen();

                logger.info(
                        "Logout für Benutzer ID={}.",
                        benutzerId
                );

                yield true;
            }

            case "4" -> {

                MenueAnzeige.clearScreen();

                logger.info(
                        "Menüpunkt 4 (CSV-Export) ausgewählt. Benutzer ID={}.",
                        benutzerId
                );

                System.out.println("CSV-Export wird gestartet...");

                Optional<KalenderEntity> kalenderOptional =
                        kalenderRepository.findKalenderByUserId(benutzerId);

                if (kalenderOptional.isEmpty()) {
                    logger.warn(
                            "Kein Kalender für Benutzer ID={} gefunden.",
                            benutzerId
                    );

                    System.out.println("Kein Kalender gefunden.");
                    pause(scanner);

                } else {
                    KalenderEntity kalender = kalenderOptional.get();

                    userInterface.exportiereKalender(kalender.getId());
                    System.out.println("Kalender wurde exportiert.");

                    pause(scanner);

                }

                yield true;
            }

            case "5" -> {

                logger.info(
                        "Beenden über Menü gewählt (Benutzer ID={}).",
                        benutzerId
                );

                MenueAnzeige.clearScreen();

                System.out.println("Anwendung wird beendet...");

                yield false;
            }

            default -> {

                logger.debug(
                        "Ungültige Hauptmenü-Eingabe '{}'.",
                        input
                );

                MenueAnzeige.clearScreen();

                System.out.println(UNGUELTIGE_EINGABE);

                pause(scanner);

                yield true;
            }
        };
    }

    private void bearbeiteKalender(
            Scanner scanner,
            UserEntity benutzer) {

        MenueAnzeige.kalenderBearbeiten();

        System.out.print("Auswahl: ");

        String subInput = scanner.nextLine().strip();

        switch (subInput) {

            case "1" ->
                    erstelleTermin(scanner, benutzer);

            case "2" -> {

                logger.debug(
                        "Menüpunkt 'Termin löschen' (UC2) aufgerufen (Benutzer ID={}).",
                        benutzer.getId()
                );

                userInterface.loescheTerminAusKonsolenEingabe(scanner, benutzer);

                pause(scanner);
            }

            case "3" -> {

                logger.debug("Menüpunkt 'Termin anpassen' (UC3) aufgerufen.");

                MenueAnzeige.clearScreen();

                try {
                    Integer ownerId = benutzer.getId();

                    List<Termin> termine =
                            terminService.findeKalenderTermine(ownerId);

                    userInterface.zeigeTermine(termine, ownerId);

                    System.out.print("Termin-ID zum Ändern: ");

                    if (!scanner.hasNextLine()) {
                        throw new IllegalStateException("Eingabe beendet.");
                    }

                    Integer terminId =
                            Integer.valueOf(scanner.nextLine().strip());

                    Termin aktuell = termine.stream()
                            .filter(termin -> terminId.equals(termin.getId()))
                            .findFirst()
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Der Termin ist nicht in deinem Kalender vorhanden."
                            ));

                    userInterface.zeigeTermine(List.of(aktuell), ownerId);

                    if (!ownerId.equals(aktuell.getTerminOwnerId())) {

                        boolean entfernen = TerminEingabe.ganztaegig(
                                scanner,
                                "Eigene Teilnahme entfernen? (j/n): ",
                                false,
                                "Eingabe beendet."
                        );

                        if (entfernen) {
                            terminService.entferneEigeneTeilnahme(ownerId, terminId);
                            System.out.println("Deine Teilnahme wurde entfernt.");
                        }

                        break;
                    }

                    Termin geaendert = terminAenderung.aendere(
                            scanner,
                            aktuell,
                            teilnehmer -> terminTeilnehmerService.pruefeTeilnehmer(
                                    teilnehmer,
                                    ownerId
                            )
                    );

                    terminService.aendereTermin(
                            ownerId,
                            terminId,
                            geaendert
                    );

                    System.out.println("Termin wurde erfolgreich aktualisiert.");

                } catch (IllegalArgumentException
                         | IllegalStateException
                         | TerminUpdateException e) {

                    System.out.println(
                            "Termin konnte nicht aktualisiert werden: "
                                    + e.getMessage()
                    );
                }

                pause(scanner);
            }

            default -> {

                logger.debug(
                        "Ungültige Untermenü-Eingabe '{}'.",
                        subInput
                );

                MenueAnzeige.clearScreen();

                System.out.println(UNGUELTIGE_EINGABE);

                pause(scanner);
            }
        }
    }

    private void erstelleTermin(
            Scanner scanner,
            UserEntity benutzer) {

        Integer benutzerId = benutzer.getId();

        Optional<KalenderEntity> kalenderOptional =
                kalenderRepository.findKalenderByUserId(benutzerId);

        if (kalenderOptional.isEmpty()) {
            logger.warn(
                    "Kein Kalender gefunden für Benutzer ID={}.",
                    benutzerId
            );

            MenueAnzeige.clearScreen();

            System.out.println(
                    "Für diesen Benutzer wurde kein Kalender gefunden."
            );

            pause(scanner);
            return;
        }

        KalenderEntity kalender = kalenderOptional.get();

        speichereNeuenTermin(scanner, kalender.getId(), benutzer);
    }

    private void speichereNeuenTermin(
            Scanner scanner,
            Integer kalenderId,
            UserEntity benutzer) {

        Integer benutzerId = benutzer.getId();
        String username = benutzer.getVorname();

        MenueAnzeige.clearScreen();

        System.out.println("=== Termin erstellen ===");
        System.out.println();

        try {
            Termin termin = terminCreation.create(
                    scanner,
                    username,
                    teilnehmer -> terminTeilnehmerService.pruefeTeilnehmer(
                            teilnehmer,
                            benutzerId
                    )
            );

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
