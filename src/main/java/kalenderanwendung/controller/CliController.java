package kalenderanwendung.controller;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.appointment_management.TerminCreation;
import kalenderanwendung.appointment_management.TerminAenderung;
import kalenderanwendung.appointment_management.TerminEingabe;
import kalenderanwendung.domaenen.termin.TerminUpdateException;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerService;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserService;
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
    private final DataBaseControl dataBaseControl;
    private final UserService userService;
    private final TerminService terminService;
    private final KalenderRepository kalenderRepository;
    private final TerminTeilnehmerService terminTeilnehmerService;

    public CliController(
            UserInterface userInterface,
            DataBaseControl dataBaseControl,
            UserService userService,
            TerminService terminService,
            KalenderRepository kalenderRepository,
            TerminTeilnehmerService terminTeilnehmerService) {

        this.userInterface = userInterface;
        this.dataBaseControl = dataBaseControl;
        this.userService = userService;
        this.terminService = terminService;
        this.kalenderRepository = kalenderRepository;
        this.terminTeilnehmerService = terminTeilnehmerService;
    }

    private void pause(Scanner scanner) {
        System.out.println();
        System.out.print("Enter drücken, um fortzufahren...");
        scanner.nextLine();
    }


    public void start() {
        try (Scanner scanner = new Scanner(System.in)) {

            logger.info("CLI-Dialog gestartet.");

            UserInterface.clearScreen();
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

                System.out.println(
                        "Ungültige Eingabe. Bitte 1 oder 2 eingeben."
                );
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


    private void registriereNeuenNutzer(Scanner scanner) {

        UserInterface.clearScreen();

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
            if (!eingabe.isEmpty()) {
                return eingabe;
            }
            System.out.println("Dieses Feld darf nicht leer sein. Bitte erneut eingeben.");
        }
    }
    private String leseEmail(Scanner scanner) {

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        return Optional.of(email)
                .filter(e -> !e.isEmpty())
                .map(e -> Optional.of(e)
                        .filter(valid -> EMAIL_PATTERN.matcher(valid).matches())
                        .orElseGet(() -> {
                            System.out.println("Bitte gib eine gültige E-Mail-Adresse ein.");
                            return null;
                        }))
                .orElseGet(() -> {
                    Optional.of(email)
                            .filter(String::isEmpty)
                            .ifPresent(empty -> System.out.println("Die E-Mail-Adresse darf nicht leer sein."));
                    return leseEmail(scanner);
                });
    }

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
                userInterface.zeigeTermine(
                        terminService.findeKalenderTermine(benutzerId),
                        benutzerId);

                pause(scanner);

                yield true;
            }

            case "2" -> {

                bearbeiteKalender(scanner, benutzer, username);

                yield true;
            }

            case "3" -> {

                UserInterface.clearScreen();

                logger.info(
                        "Logout für Benutzer ID={}.",
                        benutzerId
                );

                yield true;
            }


            case "4" -> {

                UserInterface.clearScreen();

                logger.info(
                        "Menüpunkt 4 (CSV-Export) ausgewählt. Benutzer ID={}.",
                        benutzerId
                );

                System.out.println("CSV-Export wird gestartet...");

                Optional.ofNullable(
                        kalenderRepository.findKalenderByUserId(benutzerId)
                ).ifPresentOrElse(
                        kalender -> {
                            logger.info(
                                    "Kalender für Benutzer {} gefunden (Kalender-ID={}).",
                                    benutzerId,
                                    kalender.getId()
                            );

                            System.out.println("Kalender gefunden. Export wird gestartet...");

                            userInterface.exportiereKalender(kalender.getId());
                        },
                        () -> {
                            logger.warn(
                                    "Kein Kalender für Benutzer ID={} gefunden.",
                                    benutzerId
                            );

                            System.out.println("Kein Kalender gefunden.");
                        }
                );

                pause(scanner);
                yield true;
            }



            case "5" -> {

                logger.info(
                        "Beenden über Menü gewählt (Benutzer ID={}).",
                        benutzerId
                );

                UserInterface.clearScreen();

                System.out.println("Anwendung wird beendet...");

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
                logger.debug("Menüpunkt 'Termin löschen' (UC2) aufgerufen (Benutzer ID={}).", benutzer.getId());

                userInterface.loescheTerminAusKonsolenEingabe(scanner, benutzer);

                pause(scanner);
            }

            case "3" -> {

                logger.debug("Menüpunkt 'Termin anpassen' (UC3) aufgerufen.");

                UserInterface.clearScreen();

                try {
                    Integer ownerId = benutzer.getId();
                    List<Termin> termine = terminService
                            .findeKalenderTermine(ownerId);
                    userInterface.zeigeTermine(termine, ownerId);

                    System.out.print("Termin-ID zum Ändern: ");
                    if (!scanner.hasNextLine()) {
                        throw new IllegalStateException(
                                "Eingabe beendet.");
                    }
                    Integer terminId = Integer.valueOf(
                            scanner.nextLine().strip());

                    Termin aktuell = termine.stream()
                            .filter(termin -> terminId.equals(termin.getId()))
                            .findFirst()
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Der Termin ist nicht in deinem Kalender vorhanden."));
                    userInterface.zeigeTermin(aktuell);

                    if (!ownerId.equals(aktuell.getTerminOwnerId())) {
                        boolean entfernen = TerminEingabe.ganztaegig(scanner,
                                "Eigene Teilnahme entfernen? (j/n): ", false,
                                "Eingabe beendet.");
                        if (entfernen) {
                            terminService.entferneEigeneTeilnahme(ownerId, terminId);
                            System.out.println("Deine Teilnahme wurde entfernt.");
                        }
                        break;
                    }

                    Termin geaendert = new TerminAenderung()
                            .aendere(scanner, aktuell,
                                    teilnehmer -> terminTeilnehmerService.pruefeTeilnehmer(
                                            teilnehmer, ownerId));
                    terminService.aendereTermin(
                            ownerId,
                            terminId, geaendert);
                    System.out.println(
                            "Termin wurde erfolgreich aktualisiert.");
                } catch (IllegalArgumentException
                         | IllegalStateException
                         | TerminUpdateException e) {
                    System.out.println(
                            "Termin konnte nicht aktualisiert werden: "
                                    + e.getMessage());
                }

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

    private void erstelleTermin(
            Scanner scanner,
            UserEntity benutzer,
            String username) {

        Integer benutzerId = benutzer.getId();

        KalenderEntity kalender =
                kalenderRepository.findKalenderByUserId(benutzerId);

        Optional.ofNullable(kalender).ifPresentOrElse(
                gefunden -> speichereNeuenTermin(scanner, gefunden.getId(), benutzerId, username),
                () -> {
                    logger.warn(
                            "Kein Kalender gefunden für Benutzer ID={}.",
                            benutzerId
                    );

                    UserInterface.clearScreen();

                    System.out.println(
                            "Für diesen Benutzer wurde kein Kalender gefunden."
                    );

                    pause(scanner);
                }
        );
    }

    private void speichereNeuenTermin(
            Scanner scanner,
            Integer kalenderId,
            Integer benutzerId,
            String username) {

        UserInterface.clearScreen();

        System.out.println("=== Termin erstellen ===");
        System.out.println();

        try {

            Termin termin = new TerminCreation().create(scanner, username,
                    teilnehmer -> terminTeilnehmerService.pruefeTeilnehmer(
                            teilnehmer, benutzerId));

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