package kalenderanwendung.ui.termin;

import kalenderanwendung.appointment_management.Termin;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;
import java.util.function.Consumer;

/** Erfasst die Änderungen an einem bestehenden Termin. */
@Component
public class TerminAenderung {

    private static final String EOF =
            "Eingabe beendet! Es wurde kein Termin geändert.";

    public Termin aendere(Scanner scanner, Termin aktuell) {
        return aendere(scanner, aktuell, teilnehmer -> { });
    }

    public Termin aendere(Scanner scanner, Termin aktuell,
                          Consumer<List<String>> teilnehmerPruefung) {
        if (scanner == null) {
            throw new IllegalArgumentException("Der Scanner darf nicht null sein.");
        }
        if (aktuell == null) {
            throw new IllegalArgumentException(
                    "Es wurde kein Termin zum Ändern übergeben.");
        }

        System.out.println("=== Termin anpassen ===");
        System.out.println("Termin-Owner (unveränderlich): "
                + aktuell.getTerminOwner());

        String titel = TerminEingabe.textMitStandard(scanner,
                "Titel [" + aktuell.getTitel() + "]: ",
                aktuell.getTitel(), EOF);

        boolean ganztaegig = TerminEingabe.ganztaegig(scanner,
                "Ganztägig? (j/n) ["
                        + (aktuell.isGanztaegig() ? "j" : "n") + "]: ",
                aktuell.isGanztaegig(), EOF);

        LocalDateTime begin = TerminEingabe.begin(scanner,
                "Beginn [" + format(aktuell.getBegin()) + "]: ",
                aktuell.getBegin(), EOF);

        LocalDateTime ende;
        if (ganztaegig) {
            LocalDate datum = TerminEingabe.datum(scanner,
                    "Datum [" + TerminEingabe.DATUM_FORMAT.format(begin.toLocalDate()) + "]: ",
                    begin.toLocalDate(), EOF);
            begin = datum.atStartOfDay();
            ende = datum.atTime(23, 59);
        } else {
            ende = TerminEingabe.endeMitStandard(scanner,
                    "Ende [" + format(aktuell.getEnd()) + "]: ",
                    begin, aktuell.getEnd(), EOF);
        }

        String beschreibung = TerminEingabe.textMitStandard(scanner,
                "Beschreibung [" + aktuell.getNotiz() + "]: ",
                aktuell.getNotiz(), EOF);

        String alteTeilnehmer = String.join(", ",
                aktuell.getTeilnehmer().stream().map(String::valueOf).toList());
        List<String> teilnehmer = TerminEingabe.teilnehmerMitPruefung(scanner,
                "Teilnehmer, durch Komma getrennt [" + alteTeilnehmer + "]: ",
                aktuell.getTeilnehmer(), EOF, teilnehmerPruefung);

        // Owner und ID werden bewusst aus dem alten Termin übernommen.
        Termin geaendert = new Termin(aktuell.getTerminOwner(), titel, begin, ende,
                beschreibung, teilnehmer);
        geaendert.setId(aktuell.getId());
        geaendert.setTerminOwnerId(aktuell.getTerminOwnerId());
        geaendert.setGanztaegig(ganztaegig);
        return geaendert;
    }

    private static String format(LocalDateTime zeit) {
        return zeit == null ? "" : TerminEingabe.FORMAT.format(zeit);
    }
}
