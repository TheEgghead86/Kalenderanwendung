package kalenderanwendung.ui;
import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.domaenen.user.UserRepository;
import kalenderanwendung.exceptions.TerminNotFoundException;
import org.springframework.stereotype.Component;
import kalenderanwendung.domaenen.user.UserEntity;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

@Component
public class UserInterface {

    private final UserRepository userRepository;
    private final TerminService terminService;

    public UserInterface(UserRepository userRepository, TerminService terminService) {
        this.userRepository = userRepository;
        this.terminService = terminService;
    }

    public String bentuzerAnmeldung(Scanner sc){
        boolean isValid = true;
        String email = "";

        while(isValid) {
            System.out.println("Email eingeben");
            email = sc.nextLine();
            if (userRepository.existsByEmail(email)) {
                isValid = false;
            } else {
                System.out.println("Ungueltiger Nutzer");
            }
        }
        return userRepository.getByEmail(email).getVorname();
    }

    public static void hauptFenster(String username) {

        System.out.println("Hallo " + username);

        System.out.println("1. Kalender anzeigen");

        System.out.println("2. Kalender bearbeiten");

        System.out.println("3. Logout");

        System.out.println("4. Beenden");

    }

    public static void kalenderBearbeiten() {
        System.out.println("1. Termin erstellen");

        System.out.println("2. Termin löschen");

        System.out.println("3. Termin anpassen");
    }

    public UserEntity benutzerAnmelden(Scanner scanner) {
        while (true) {
            System.out.println("Email eingeben");
            String email = scanner.nextLine().strip();

            UserEntity benutzer = userRepository.findByEmail(email);

            if (benutzer != null) {
                return benutzer;
            }

            System.out.println("Ungültiger Nutzer");
        }
    }

    public void loescheTerminAusKonsolenEingabe(Scanner scanner) {
        System.out.println("--- Termin löschen ---");
        System.out.println("An welchem Tag liegt der Termin? (Format: dd.MM.yyyy, z.B. 01.06.2026):");
        String datumInput = scanner.nextLine();

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            LocalDate tag = LocalDate.parse(datumInput.trim(), formatter);

            System.out.println("Hole Termine für den " + tag + "...");

            List<TerminEntity> termineAmTag = terminService.getTermineFuerDatum(tag);

            if (termineAmTag.isEmpty()) {
                System.out.println("An diesem Tag wurden keine Termine gefunden.");
                return;
            }

            System.out.println("\nBitte wähle den zu löschenden Termin aus:");
            for (int i = 0; i < termineAmTag.size(); i++) {
                TerminEntity t = termineAmTag.get(i);
                System.out.println("[" + (i + 1) + "] " + t.getTitel() + " (Start: " + t.getAnfang() + ")");
            }

            System.out.print("\nEingabe (Nummer): ");
            String auswahlInput = scanner.nextLine();
            int auswahlIndex = Integer.parseInt(auswahlInput.trim()) - 1;

            if (auswahlIndex < 0 || auswahlIndex >= termineAmTag.size()) {
                System.out.println("Fehler: Ungültige Auswahl. Bitte wähle eine Nummer aus der Liste.");
                return;
            }

            TerminEntity gewaehlterTermin = termineAmTag.get(auswahlIndex);

            terminService.historisiereTermin(gewaehlterTermin.getId());

            System.out.println("Erfolg: Der Termin \"" + gewaehlterTermin.getTitel() + "\" wurde geloescht.");

        } catch (TerminNotFoundException e) {
            System.out.println("Fachlicher Fehler " + e.getMessage());
        } catch (DateTimeParseException e) {
            System.out.println("Fehler: Das Datumsformat war ungültig. Bitte nutze exakt dd.MM.yyyy.");
        } catch (NumberFormatException e) {
            System.out.println("Fehler: Bitte gib eine gültige Zahl ein.");
        } catch (Exception e) {
            System.out.println("Fehler beim Löschen: " + e.getMessage());
        }
    }
}
