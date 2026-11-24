package kalenderanwendung.controller;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.appointment_management.TerminAenderung;
import kalenderanwendung.appointment_management.TerminCreation;
import kalenderanwendung.domaenen.termin.TerminUpdateException;
import kalenderanwendung.ui.UserInterface;
import kalenderanwendung.domaenen.user.UserService;
import org.springframework.stereotype.Component;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import java.util.List;
import java.util.Scanner;

@Component
public class CliController {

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

    public void start() {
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
                            case "2" -> System.out.println("Schnittstelle zu UC2");
                            case "3" -> {
                                try {
                                    List<Termin> termine = terminService
                                            .findeTermine(angemeldeterBenutzer.getId());
                                    userInterface.zeigeTermine(termine);

                                    System.out.print("Termin-ID zum Ändern: ");
                                    if (!scanner.hasNextLine()) {
                                        throw new IllegalStateException(
                                                "Eingabe beendet.");
                                    }
                                    Integer terminId = Integer.valueOf(
                                            scanner.nextLine().strip());

                                    Termin aktuell = terminService.findeTermin(
                                            terminId, angemeldeterBenutzer.getId());
                                    userInterface.zeigeTermin(aktuell);

                                    Termin geaendert = new TerminAenderung()
                                            .aendere(scanner, aktuell);
                                    terminService.aendereTermin(
                                            angemeldeterBenutzer.getId(),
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
                            }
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