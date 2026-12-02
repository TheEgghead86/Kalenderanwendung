package kalenderanwendung.ui;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.domaenen.termin.CsvExportService;
import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserRepository;
import kalenderanwendung.exceptions.TerminNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

@Component
public class UserInterface {

    private static final Logger logger = LoggerFactory.getLogger(UserInterface.class);
    private static final DateTimeFormatter DATUM_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final CsvExportService csvExportService;
    private final UserRepository userRepository;
    private final TerminService terminService;

    public UserInterface(UserRepository userRepository, TerminService terminService, CsvExportService csvExportService) {
        this.userRepository = userRepository;
        this.terminService = terminService;
        this.csvExportService = csvExportService;
    }

    public UserEntity benutzerAnmelden(Scanner scanner) {
        MenueAnzeige.clearScreen();
        logger.debug("Login-Dialog gestartet.");
        System.out.println("=== Login ===");
        String meldung = null;

        while (true) {
            if (meldung != null) {
                System.out.println(meldung);
                System.out.println();
            }
            System.out.print("Email: ");
            String email = scanner.nextLine().strip();
            logger.debug("Login-Versuch für E-Mail '{}'.", email);

            UserEntity benutzer = userRepository.findByEmailIgnoreCase(email);
            if (benutzer != null) {
                Integer benutzerId = benutzer.getId();
                logger.info("Erfolgreicher Login für Benutzer ID={}.", benutzerId);
                return benutzer;
            }
            logger.warn("Fehlgeschlagener Login-Versuch für E-Mail '{}'.", email);
            meldung = "Ungültiger Nutzer. Bitte erneut versuchen.";
        }
    }

    public void loescheTerminAusKonsolenEingabe(Scanner scanner, UserEntity aktuellerBenutzer) {
        if (aktuellerBenutzer == null || aktuellerBenutzer.getId() == null) {
            logger.warn("Termin-Löschen abgebrochen: Kein gültiger Benutzer angemeldet.");
            System.out.println("Fehler: Kein gültiger Benutzer angemeldet.");
            return;
        }

        Integer benutzerId = aktuellerBenutzer.getId();

        logger.debug("Dialog 'Termin löschen' gestartet für Benutzer ID={}.", benutzerId);
        System.out.println("--- Termin löschen ---");
        System.out.println("An welchem Tag liegt der Termin? (Format: dd.MM.yyyy):");

        String datumInput = scanner.nextLine().trim();

        try {
            LocalDate tag = LocalDate.parse(datumInput, DATUM_FORMATTER);

            List<TerminEntity> termine = terminService.getTermineFuerBenutzerUndDatum(benutzerId, tag);

            if (termine.isEmpty()) {
                logger.info("Keine Termine für Benutzer ID={} am Datum {} gefunden.", benutzerId, tag);
                System.out.println("An diesem Tag wurden keine Termine gefunden.");
                return;
            }

            TerminEntity gewaehlterTermin = waehleTerminAus(scanner, termine);

            if (gewaehlterTermin == null) {
                return;
            }

            terminService.historisiereTerminFuerBenutzer(gewaehlterTermin.getId(), benutzerId);

            logger.info("Termin ID={} ('{}') für Benutzer ID={} erfolgreich gelöscht.",
                    gewaehlterTermin.getId(), gewaehlterTermin.getTitel(), benutzerId);

            System.out.println("Erfolg: Der Termin \"" + gewaehlterTermin.getTitel() + "\" wurde gelöscht.");

        } catch (DateTimeParseException e) {
            logger.warn("Ungültiges Datumsformat beim Termin-Löschen: '{}'.", datumInput);
            System.out.println("Fehler: Bitte nutze das Datumsformat dd.MM.yyyy.");

        } catch (NumberFormatException e) {
            logger.warn("Ungültige Zahlenangabe bei der Termin-Auswahl.", e);
            System.out.println("Fehler: Bitte gib eine gültige Zahl ein.");

        } catch (TerminNotFoundException e) {
            logger.warn("Termin nicht gefunden oder keine Berechtigung: {}", e.getMessage());
            System.out.println("Fehler: " + e.getMessage());

        } catch (IllegalArgumentException e) {
            logger.error("Fehler beim Löschen eines Termins: {}", e.getMessage(), e);
            System.out.println("Fehler beim Löschen: " + e.getMessage());
        }
    }


    private TerminEntity waehleTerminAus(Scanner scanner, List<TerminEntity> termine) {
        MenueAnzeige.clearScreen();
        while (true) {
            System.out.println("\nBitte wähle den zu löschenden Termin aus (0 = Abbrechen):");

            for (int i = 0; i < termine.size(); i++) {
                TerminEntity termin = termine.get(i);

                System.out.println("[" + (i + 1) + "] "
                        + termin.getTitel()
                        + " (Start: " + termin.getAnfang() + ")");
            }

            System.out.print("\nEingabe (Nummer): ");
            String eingabe = scanner.nextLine().trim();

            int nummer;
            try {
                nummer = Integer.parseInt(eingabe);
            } catch (NumberFormatException e) {
                logger.warn("Ungültige Termin-Auswahl (keine Zahl): {}", eingabe);
                System.out.println("Fehler: Bitte gib eine gültige Nummer ein.");
                nummer = -1;
            }

            if (nummer == 0) {
                return null;
            }

            int index = nummer - 1;
            if (index >= 0 && index < termine.size()) {
                return termine.get(index);
            }

            if (nummer != -1) {
                logger.warn("Ungültige Termin-Auswahl: {}", nummer);
                System.out.println("Fehler: Bitte wähle eine Nummer zwischen 1 und "
                        + termine.size() + " oder 0 zum Abbrechen.");
            }
        }
    }



    public void exportiereKalender(Integer kalenderId) {
        Path zielDatei = Path.of("export", "mein-kalender.csv");

        try {
            Files.createDirectories(zielDatei.getParent());
            csvExportService.exportiereKalenderAlsCsv(kalenderId, zielDatei);

            logger.info("Kalender {} erfolgreich exportiert nach {}.",
                    kalenderId, zielDatei.toAbsolutePath());

            System.out.println("Kalender wurde erfolgreich exportiert.");
            System.out.println("Datei: " + zielDatei.toAbsolutePath());

        } catch (IOException e) {
            logger.error("CSV-Export für Kalender {} fehlgeschlagen.", kalenderId, e);
            System.out.println("Fehler beim CSV-Export: " + e.getMessage());
        }
    }

    public void zeigeTermine(List<Termin> termine, Integer userId) {
        if (termine == null || termine.isEmpty()) {
            System.out.println("Keine Termine vorhanden.");
            return;
        }


        boolean einladungenVorhanden = false;

        for (Termin termin : termine) {
            if (!userId.equals(termin.getTerminOwnerId())) {
                if (!einladungenVorhanden) {
                    System.out.println("----------------------------------------");
                    System.out.println("Eingeladene Termine:");
                    einladungenVorhanden = true;
                }
            }

            System.out.println(beschreibe(termin));
        }
    }


    private String beschreibe(Termin termin) {
        return "[ID: " + termin.getId() + "] " + termin.getTitel()
                + " (Start: " + termin.getBegin() + ")";
    }

}
