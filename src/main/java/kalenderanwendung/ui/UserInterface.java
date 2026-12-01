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
import java.util.Optional;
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

    @SuppressWarnings("PMD.SystemPrintln")
    public static void clearScreen() {
        logger.trace("Konsolenbildschirm geleert.");
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    @SuppressWarnings("PMD.SystemPrintln")
    public static void hauptFenster(String username) {
        clearScreen();
        logger.debug("Hauptmenü geöffnet für Benutzer '{}'.", username);
        System.out.println("=== Kalender Anwendung ===");
        System.out.println("Hallo " + username);
        System.out.println();
        System.out.println("  1. Kalender anzeigen");
        System.out.println("  2. Kalender bearbeiten");
        System.out.println("  3. Logout");
        System.out.println("  4. Kalender als CSV Exportieren");
        System.out.println("  5. Beenden");
        System.out.println();
    }

    @SuppressWarnings("PMD.SystemPrintln")
    public static void kalenderBearbeiten() {
        clearScreen();
        logger.debug("Menü 'Kalender bearbeiten' geöffnet.");
        System.out.println("=== Kalender bearbeiten ===");
        System.out.println();
        System.out.println("  1. Termin erstellen");
        System.out.println("  2. Termin löschen");
        System.out.println("  3. Termin anpassen");
        System.out.println();
    }

    @SuppressWarnings("PMD.SystemPrintln")
    public UserEntity benutzerAnmelden(Scanner scanner) {
        clearScreen();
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

    @SuppressWarnings("PMD.SystemPrintln")
    public void loescheTerminAusKonsolenEingabe(Scanner scanner, UserEntity aktuellerBenutzer) {
        if (aktuellerBenutzer == null || aktuellerBenutzer.getId() == null) {
            logger.warn("Termin-Löschen abgebrochen: Kein gültiger Benutzer angemeldet.");
            System.out.println("Fehler: Kein gültiger Benutzer angemeldet.");
            return;
        }

        Integer benutzerId = aktuellerBenutzer.getId();
        logger.debug("Dialog 'Termin löschen' gestartet für Benutzer ID={}.", benutzerId);
        System.out.println("--- Termin löschen ---");
        System.out.println("An welchem Tag liegt der Termin? (Format: dd.MM.yyyy, z.B. 01.06.2026):");
        String datumInput = scanner.nextLine();
        String trimmedDatum = datumInput.trim();

        try {
            LocalDate tag = LocalDate.parse(trimmedDatum, DATUM_FORMATTER);
            logger.debug("Suche Termine für Benutzer ID={} am Datum {}.", benutzerId, tag);
            System.out.println("Hole Termine für den " + tag + "...");

            List<TerminEntity> termineAmTag = terminService.getTermineFuerBenutzerUndDatum(benutzerId, tag);
            int anzahlTermine = termineAmTag.size();
            logger.debug("{} Termin(e) für Benutzer ID={} am Datum {} gefunden.", anzahlTermine, benutzerId, tag);

            if (termineAmTag.isEmpty()) {
                logger.info("Keine Termine für Benutzer ID={} am Datum {} gefunden.", benutzerId, tag);
                System.out.println("An diesem Tag wurden in deinem Kalender keine Termine gefunden.");
                return;
            }

            System.out.println("\nBitte wähle den zu löschenden Termin aus:");
            for (int i = 0; i < anzahlTermine; i++) {
                TerminEntity t = termineAmTag.get(i);
                System.out.println("[" + (i + 1) + "] " + t.getTitel() + " (Start: " + t.getAnfang() + ")");
            }

            System.out.print("\nEingabe (Nummer): ");
            String auswahlInput = scanner.nextLine();
            String trimmedAuswahl = auswahlInput.trim();
            int auswahlIndex = Integer.parseInt(trimmedAuswahl) - 1;

            if (auswahlIndex < 0 || auswahlIndex >= anzahlTermine) {
                logger.warn("Ungültige Termin-Auswahl '{}' für Benutzer ID={} und Datum {} (Anzahl={}).",
                        trimmedAuswahl, benutzerId, tag, anzahlTermine);
                System.out.println("Fehler: Ungültige Auswahl. Bitte wähle eine Nummer aus der Liste.");
                return;
            }

            TerminEntity gewaehlterTermin = termineAmTag.get(auswahlIndex);
            Integer terminId = gewaehlterTermin.getId();
            String titel = gewaehlterTermin.getTitel();

            terminService.historisiereTerminFuerBenutzer(terminId, benutzerId);

            logger.info("Termin ID={} ('{}') für Benutzer ID={} erfolgreich gelöscht.", terminId, titel, benutzerId);
            System.out.println("Erfolg: Der Termin \"" + titel + "\" wurde geloescht.");

        } catch (TerminNotFoundException e) {
            String fehlerGrund = e.getMessage();
            logger.warn("Termin beim Löschen nicht gefunden oder nicht berechtigt (Benutzer ID={}, Eingabe='{}'): {}",
                    benutzerId, trimmedDatum, fehlerGrund);
            System.out.println("Fachlicher Fehler " + fehlerGrund);
        } catch (DateTimeParseException e) {
            logger.warn("Ungültiges Datumsformat beim Termin-Löschen: '{}'.", trimmedDatum, e);
            System.out.println("Fehler: Das Datumsformat war ungültig. Bitte nutze exakt dd.MM.yyyy.");
        } catch (NumberFormatException e) {
            logger.warn("Ungültige Zahlenangabe bei der Termin-Auswahl.", e);
            System.out.println("Fehler: Bitte gib eine gültige Zahl ein.");
        } catch (IllegalArgumentException e) {
            String fehlerGrund = e.getMessage();
            logger.error("Fehler beim Löschen eines Termins (Benutzer ID={}, Eingabe='{}'): {}",
                    benutzerId, trimmedDatum, fehlerGrund, e);
            System.out.println("Fehler beim Löschen: " + fehlerGrund);
        }
    }

    @SuppressWarnings("PMD.SystemPrintln")
    public void zeigeTermineVonNutzerAn(Integer aktuellerBenutzer) {

        if (aktuellerBenutzer == null) {
            logger.warn("Terminübersicht abgebrochen: Keine Benutzer-ID vorhanden.");
            System.out.println("Fehler: Kein Benutzer angemeldet.");
            return;
        }

        logger.debug("Suche Termine für Benutzer ID={}", aktuellerBenutzer);

        List<TerminEntity> termine =
                terminService.getTermineFuerBenutzer(aktuellerBenutzer);

        logger.debug("Termine für Benutzer ID={} gefunden.", aktuellerBenutzer);

        if (termine.isEmpty()) {
            logger.info("Keine Termine für Benutzer ID={} gefunden.",
                    aktuellerBenutzer);
            System.out.println("In deinem Kalender wurden keine Termine gefunden.");
            return;
        }

        System.out.println("\n== Terminübersicht ==");

        for (int i = 0; i < termine.size(); i++) {
            TerminEntity termin = termine.get(i);

            System.out.println(
                    "[" + (i + 1) + "] "
                            + termin.getTitel()
                            + " (Start: " + termin.getAnfang() + ")"
            );
        }
    }



    public void exportiereKalender(Integer kalenderId) {
        Path zielDatei = Path.of("/app/export/mein-kalender.csv");

        try {
            Files.createDirectories(zielDatei.getParent());
            csvExportService.exportiereKalenderAlsCsv(kalenderId, zielDatei);

            Optional.ofNullable(kalenderId).ifPresent(id ->
                    logger.info(
                            "Kalender {} erfolgreich exportiert nach {}.",
                            id,
                            zielDatei.toAbsolutePath()
                    )
            );

            System.out.println("Kalender wurde erfolgreich exportiert.");
            System.out.println("Datei: " + zielDatei.toAbsolutePath());

        } catch (IOException e) {
            Optional.ofNullable(e).ifPresent(exception ->
                    logger.error(
                            "CSV-Export für Kalender {} fehlgeschlagen.",
                            kalenderId,
                            exception
                    )
            );

            System.out.println("Fehler beim CSV-Export: " + e.getMessage());
        }
    }




    public void zeigeTermine(List<Termin> termine) {
        if (termine == null || termine.isEmpty()) {
            System.out.println("Keine Termine vorhanden.");
            return;
        }
        for (Termin termin : termine) {
            System.out.println(beschreibe(termin));
        }
    }

    public void zeigeTermin(Termin termin) {
        if (termin == null) {
            System.out.println("Kein Termin gefunden.");
            return;
        }
        System.out.println(beschreibe(termin));
    }

    public void zeigeTermine(List<Termin> termine, Integer userId) {
        if (termine == null || termine.isEmpty()) {
            System.out.println("Keine Termine vorhanden.");
            return;
        }
        for (Termin termin : termine) {
            if (userId.equals(termin.getTerminOwnerId())) {
                zeigeTermin(termin);
            }
        }
        List<Termin> einladungen = termine.stream()
                .filter(termin -> !userId.equals(termin.getTerminOwnerId())).toList();
        if (!einladungen.isEmpty()) {
            System.out.println("----------------------------------------");
            System.out.println("Eingeladene Termine:");
            zeigeTermine(einladungen);
        }
    }

    private String beschreibe(Termin termin) {
        return "ID: " + termin.getId()
                + " | Titel: " + termin.getTitel()
                + " | " + (termin.isGanztaegig()
                        ? "ganztägig am " + termin.getBegin().toLocalDate()
                        : "Beginn: " + termin.getBegin() + " | Ende: " + termin.getEnd())
                + " | Owner: " + termin.getTerminOwner();
    }

}
