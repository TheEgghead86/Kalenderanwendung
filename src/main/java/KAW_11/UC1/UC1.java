package KAW_11.UC1;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;

public class UC1 {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("dd.MM.uuuu HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    public Termin erstellen(Scanner scanner, String terminOwner) {

        //ist ein TerminOwner vorhanden
        if (terminOwner == null || terminOwner.isBlank()) {
            throw new IllegalArgumentException("Ein Termin benötigt einen Besitzer.");
        }

        //starte den Termin-Erstellung-Vorgang
        System.out.println("=== Termin erstellen ===");
        //Titel dard nicht blank/null sein
        String titel = pflichtText(scanner, "Titel: ");
        //Eingabe des Termin-Starts
        LocalDateTime begin = zeitpunkt(scanner, "Beginn (TT.MM.JJJJ HH:mm): ");
        //Eingabe Termin-Ende //Pruefung auf Ende vor Beginn
        LocalDateTime end;
        do {
            end = zeitpunkt(scanner, "Ende (TT.MM.JJJJ HH:mm): ");
            if (!end.isAfter(begin)) {
                System.out.println("Das Ende muss nach dem Beginn liegen.");
            }
        } while (!end.isAfter(begin));

        String beschreibung = zeile(scanner, "Beschreibung (optional): ");
        String eingabe = zeile(scanner,
                "Teilnehmer, durch Komma getrennt (optional): ");
        List<String> teilnehmer = new ArrayList<>();
        for (String name : eingabe.split(",")) {
            if (!name.isBlank()) {
                teilnehmer.add(name.strip());
            }
        }

        // Das Objekt wird erst nach vollständiger Eingabe erzeugt.
        return new Termin(terminOwner, titel, begin, end,
                beschreibung, List.copyOf(teilnehmer));
    }

    private static LocalDateTime zeitpunkt(Scanner scanner, String frage) {
        while (true) {
            try {
                return LocalDateTime.parse(zeile(scanner, frage), FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Ungültiger Zeitpunkt. Beispiel: 05.11.2026 14:30");
            }
        }
    }

    private static String pflichtText(Scanner scanner, String frage) {
        while (true) {
            String text = zeile(scanner, frage);
            if (!text.isBlank()) {
                return text;
            }
            System.out.println("Die Eingabe darf nicht leer sein.");
        }
    }

    private static String zeile(Scanner scanner, String frage) {
        System.out.print(frage);
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException(
                    "Eingabe beendet! Es wurde kein Termin erstellt.");
        }
        return scanner.nextLine().strip();
    }

    // Separater Einstieg zum Ausprobieren ohne Spring und Datenbank.
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String owner = pflichtText(scanner, "Terminbesitzer: ");
        Termin termin = new UC1().erstellen(scanner, owner);
        System.out.println("Terminobjekt erstellt: " + termin.getTitel());
    }
}

