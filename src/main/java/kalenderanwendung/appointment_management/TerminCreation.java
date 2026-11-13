package kalenderanwendung.appointment_management;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;

public class TerminCreation {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("dd.MM.uuuu HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    public Termin create(Scanner scanner, String terminOwner) {

        //ist ein TerminOwner vorhanden
        if (terminOwner == null || terminOwner.isBlank()) {
            throw new IllegalArgumentException("Ein Termin benötigt einen Besitzer.");
        }

        //starte den Termin-Erstellung-Vorgang
        System.out.println("=== Termin erstellen ===");
        //Titel dard nicht blank/null sein
        String titel = mandatoryText(scanner, "Titel: ");
        //Eingabe des Termin-Starts
        LocalDateTime begin = time(scanner, "Beginn (TT.MM.JJJJ HH:mm): ");
        //Eingabe Termin-Ende //Pruefung auf Ende vor Beginn
        LocalDateTime end;
        do {
            end = time(scanner, "Ende (TT.MM.JJJJ HH:mm): ");
            if (!end.isAfter(begin)) {
                System.out.println("Das Ende muss nach dem Beginn liegen.");
            }
        } while (!end.isAfter(begin));

        String beschreibung = line(scanner, "Beschreibung (optional): ");
        String eingabe = line(scanner,
                "Teilnehmer, durch Komma getrennt (optional): ");
        List<String> teilnehmer = new ArrayList<>();
        for (String name : eingabe.split(",")) {
            if (!name.isBlank()) {
                teilnehmer.add(name.strip());
            }
        }

        System.out.println("Terminobjekt wird erstellt: " + titel);

        // Das Objekt wird erst nach vollständiger Eingabe erzeugt.
        return new Termin(terminOwner, titel, begin, end,
                beschreibung, List.copyOf(teilnehmer));
    }

    private static LocalDateTime time(Scanner scanner, String frage) {
        while (true) {
            try {
                return LocalDateTime.parse(line(scanner, frage), FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Ungültiger Zeitpunkt. Beispiel: 05.11.2026 14:30");
            }
        }
    }

    private static String mandatoryText(Scanner scanner, String frage) {
        while (true) {
            String text = line(scanner, frage);
            if (!text.isBlank()) {
                return text;
            }
            System.out.println("Die Eingabe darf nicht leer sein.");
        }
    }

    private static String line(Scanner scanner, String frage) {
        System.out.print(frage);
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException(
                    "Eingabe beendet! Es wurde kein Termin erstellt.");
        }
        return scanner.nextLine().strip();
    }

}

