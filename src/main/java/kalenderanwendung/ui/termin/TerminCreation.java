package kalenderanwendung.ui.termin;

import kalenderanwendung.appointment_management.Termin;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;
import java.util.function.Consumer;

@Component
public class TerminCreation {

    private static final String EOF =
            "Eingabe beendet! Es wurde kein Termin erstellt.";

    public Termin create(Scanner scanner, String terminOwner) {
        return create(scanner, terminOwner, teilnehmer -> { });
    }

    public Termin create(Scanner scanner, String terminOwner,
                         Consumer<List<String>> teilnehmerPruefung) {

        //ist ein TerminOwner vorhanden
        if (terminOwner == null || terminOwner.isBlank()) {
            throw new IllegalArgumentException("Ein Termin benötigt einen Besitzer.");
        }

        System.out.println("=== Termin erstellen ===");
        //Titel dard nicht blank/null sein
        String titel = TerminEingabe.mandatoryText(scanner, "Titel: ");

        boolean ganztaegig = TerminEingabe.ganztaegig(
                scanner, "Ganztägig? (j/n): ", false, EOF);

        LocalDateTime begin = ganztaegig
                ? TerminEingabe.datum(scanner, "Beginn (dd.MM.yyyy): ", null, EOF).atStartOfDay()
                : TerminEingabe.zeitpunktMitUhrzeit(
                scanner, "Beginn (dd.MM.yyyy. HH:MM): ", null, EOF);

        LocalDateTime end;
        if (ganztaegig) {
            LocalDate datum = TerminEingabe.datum(scanner,
                    "Datum [" + TerminEingabe.DATUM_FORMAT.format(begin.toLocalDate()) + "]: ",
                    begin.toLocalDate(), EOF);
            begin = datum.atStartOfDay();
            end = datum.atTime(23, 59);
        } else {
            end = TerminEingabe.zeitpunktMitUhrzeit(scanner,
                    "Ende (dd.MM.yyyy. HH:MM): ", begin, EOF);
        }

        String beschreibung = TerminEingabe.line(
                scanner, "Beschreibung (optional): ");
        List<String> teilnehmer = TerminEingabe.teilnehmerMitPruefung(
                scanner, "Teilnehmer, durch Komma getrennt (optional): ",
                null, EOF, teilnehmerPruefung);

        System.out.println("Terminobjekt wird erstellt: " + titel);

        Termin termin = new Termin(terminOwner, titel, begin, end,
                beschreibung, teilnehmer);
        termin.setGanztaegig(ganztaegig);
        return termin;
    }
}
