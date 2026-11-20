package kalenderanwendung.ui;

import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserRepository;
import kalenderanwendung.exceptions.TerminNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

@Component
public class UserInterface {

    private static final Logger logger = LoggerFactory.getLogger(UserInterface.class);
    private static final DateTimeFormatter DATUM_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final UserRepository userRepository;
    private final TerminService terminService;

    public UserInterface(UserRepository userRepository, TerminService terminService) {
        this.userRepository = userRepository;
        this.terminService = terminService;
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
        System.out.println("  4. Beenden");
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

            UserEntity benutzer = userRepository.findByEmail(email);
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
    public void loescheTerminAusKonsolenEingabe(Scanner scanner) {
        logger.debug("Dialog 'Termin löschen' gestartet.");
        System.out.println("--- Termin löschen ---");
        System.out.println("An welchem Tag liegt der Termin? (Format: dd.MM.yyyy, z.B. 01.06.2026):");
        String datumInput = scanner.nextLine();
        String trimmedDatum = datumInput.trim();

        try {
            LocalDate tag = LocalDate.parse(trimmedDatum, DATUM_FORMATTER);
            logger.debug("Suche Termine für Datum {}.", tag);
            System.out.println("Hole Termine für den " + tag + "...");

            List<TerminEntity> termineAmTag = terminService.getTermineFuerDatum(tag);
            int anzahlTermine = termineAmTag.size();
            logger.debug("{} Termin(e) für Datum {} gefunden.", anzahlTermine, tag);

            if (termineAmTag.isEmpty()) {
                logger.info("Keine Termine für Datum {} gefunden.", tag);
                System.out.println("An diesem Tag wurden keine Termine gefunden.");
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
                logger.warn("Ungültige Termin-Auswahl '{}' für Datum {} (Anzahl={}).",
                        trimmedAuswahl, tag, anzahlTermine);
                System.out.println("Fehler: Ungültige Auswahl. Bitte wähle eine Nummer aus der Liste.");
                return;
            }

            TerminEntity gewaehlterTermin = termineAmTag.get(auswahlIndex);
            Integer terminId = gewaehlterTermin.getId();
            String titel = gewaehlterTermin.getTitel();
            logger.info("Historisiere Termin ID={} test", terminId);

            terminService.historisiereTermin(terminId);

            logger.info("Termin ID={} ('{}') erfolgreich gelöscht.", terminId, titel);
            System.out.println("Erfolg: Der Termin \"" + titel + "\" wurde geloescht.");

        } catch (TerminNotFoundException e) {
            String fehlerGrund = e.getMessage();
            logger.warn("Termin beim Löschen nicht gefunden (Eingabe='{}'): {}", trimmedDatum, fehlerGrund);
            System.out.println("Fachlicher Fehler " + fehlerGrund);
        } catch (DateTimeParseException e) {
            logger.warn("Ungültiges Datumsformat beim Termin-Löschen: '{}'.", trimmedDatum, e);
            System.out.println("Fehler: Das Datumsformat war ungültig. Bitte nutze exakt dd.MM.yyyy.");
        } catch (NumberFormatException e) {
            logger.warn("Ungültige Zahlenangabe bei der Termin-Auswahl.", e);
            System.out.println("Fehler: Bitte gib eine gültige Zahl ein.");
        } catch (IllegalArgumentException e) {
            String fehlerGrund = e.getMessage();
            logger.error("Fehler beim Löschen eines Termins (Eingabe='{}'): {}", trimmedDatum, fehlerGrund, e);
            System.out.println("Fehler beim Löschen: " + fehlerGrund);
        }
    }
}