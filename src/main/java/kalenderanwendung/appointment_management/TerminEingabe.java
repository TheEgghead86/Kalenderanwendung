package kalenderanwendung.appointment_management;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gemeinsame Eingabe- und Parselogik für Termin-Erstellung und -Änderung.
 */
public final class TerminEingabe {

    public static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("dd.MM.uuuu HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    public static final DateTimeFormatter DATUM_FORMAT = DateTimeFormatter
            .ofPattern("dd.MM.uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private static final String UNGUELTIGER_ZEITPUNKT =
            "Ungültiger Zeitpunkt.";
    private static final String LEERE_EINGABE =
            "Die Eingabe darf nicht leer sein.";
    private static final String ENDE_VOR_BEGINN =
            "Das Ende muss nach dem Beginn liegen.";
    private static final String UNGUELTIGES_DATUM =
            "Ungültiges Datum.";
    private static final String UNGUELTIGE_JA_NEIN_ANTWORT =
            "Bitte 'j' oder 'n' eingeben.";

    /**
     * Erlaubt 1- oder 2-stellige Tage, Monate und Stunden, 2- oder
     * 4-stellige Jahre sowie Minuten/Sekunden mit oder ohne führende Null.
     * Die Uhrzeit ist optional; '9', '09', '9:5', '09:05' und '09:05:07'
     * sind alle gültig.
     */
    private static final Pattern DATUM_ZEIT = Pattern.compile(
            "^(\\d{1,2})\\.(\\d{1,2})\\.(\\d{2}|\\d{4})"
                    + "(?:[ tT](\\d{1,2})(?::(\\d{1,2})(?::(\\d{1,2}))?)?)?$");

    /** Reine Uhrzeit: '9', '09', '9:5', '09:05' oder '09:05:07'. */
    private static final Pattern ZEIT = Pattern.compile(
            "^(\\d{1,2})(?::(\\d{1,2})(?::(\\d{1,2}))?)?$");

    private TerminEingabe() {
    }

    public static LocalDateTime time(Scanner scanner, String frage) {
        while (true) {
            try {
                return LocalDateTime.parse(line(scanner, frage), FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println(UNGUELTIGER_ZEITPUNKT);
            }
        }
    }

    public static String mandatoryText(Scanner scanner, String frage) {
        while (true) {
            String text = line(scanner, frage);
            if (!text.isBlank()) {
                return text;
            }
            System.out.println(LEERE_EINGABE);
        }
    }

    public static String line(Scanner scanner, String frage) {
        return line(scanner, frage,
                "Eingabe beendet! Es wurde kein Termin erstellt.");
    }

    public static String line(Scanner scanner, String frage, String fehlerMeldung) {
        System.out.print(frage);
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException(fehlerMeldung);
        }
        return scanner.nextLine().strip();
    }

    /** Liest Text, wobei eine leere Eingabe den alten Wert behält. */
    public static String textMitStandard(Scanner scanner, String frage,
                                         String standard, String fehlerMeldung) {
        String eingabe = line(scanner, frage, fehlerMeldung);
        return eingabe.isEmpty() ? standard : eingabe;
    }

    /** Liest einen Zeitpunkt, wobei eine leere Eingabe den alten Wert behält. */
    public static LocalDateTime timeMitStandard(Scanner scanner, String frage,
                                                LocalDateTime standard,
                                                String fehlerMeldung) {
        if (standard == null) {
            return time(scanner, frage);
        }
        while (true) {
            String eingabe = line(scanner, frage, fehlerMeldung);
            if (eingabe.isEmpty()) {
                return standard;
            }
            try {
                return LocalDateTime.parse(eingabe, FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println(UNGUELTIGER_ZEITPUNKT);
            }
        }
    }

    /** Liest Teilnehmer, wobei eine leere Eingabe die alte Liste behält. */
    public static List<String> teilnehmerMitStandard(Scanner scanner, String frage,
                                                     List<?> standard,
                                                     String fehlerMeldung) {
        String eingabe = line(scanner, frage, fehlerMeldung);
        if (eingabe.isEmpty()) {
            if (standard == null) {
                return List.of();
            }
            List<String> alte = new ArrayList<>();
            for (Object name : standard) {
                alte.add(String.valueOf(name));
            }
            return List.copyOf(alte);
        }
        return teileTeilnehmer(eingabe);
    }

    public static List<String> teileTeilnehmer(String eingabe) {
        List<String> teilnehmer = new ArrayList<>();
        if (eingabe == null) {
            return List.copyOf(teilnehmer);
        }
        for (String name : eingabe.split(",")) {
            if (!name.isBlank()) {
                teilnehmer.add(name.strip());
            }
        }
        return List.copyOf(teilnehmer);
    }

    /** Fragt bei unbekannten Teilnehmern nur die Teilnehmerliste erneut ab. */
    public static List<String> teilnehmerMitPruefung(Scanner scanner, String frage,
                                                     List<?> standard,
                                                     String fehlerMeldung,
                                                     Consumer<List<String>> pruefung) {
        while (true) {
            List<String> teilnehmer = teilnehmerMitStandard(
                    scanner, frage, standard, fehlerMeldung);
            try {
                pruefung.accept(teilnehmer);
                return teilnehmer;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                System.out.println("Bitte die Teilnehmer erneut eingeben.");
            }
        }
    }

    /** Aktuelles Datum mit der nächsten vollen Stunde. */
    public static LocalDateTime naechsteVolleStunde() {
        return naechsteVolleStunde(LocalDateTime.now());
    }

    public static LocalDateTime naechsteVolleStunde(LocalDateTime jetzt) {
        if (jetzt == null) {
            throw new IllegalArgumentException("Der Zeitpunkt darf nicht null sein.");
        }
        return jetzt.truncatedTo(ChronoUnit.HOURS).plusHours(1);
    }

    /**
     * Parst ein Datum mit optionaler Uhrzeit. Ohne Uhrzeit wird die
     * übergebene Standardzeit verwendet.
     */
    public static LocalDateTime parseDatumZeit(String eingabe, LocalDate heute,
                                               LocalTime standardZeit) {
        if (eingabe == null || heute == null || standardZeit == null) {
            return null;
        }
        String roh = eingabe.strip();
        if (roh.equalsIgnoreCase("heute")) {
            return heute.atTime(standardZeit);
        }
        if (roh.equalsIgnoreCase("morgen")) {
            return heute.plusDays(1).atTime(standardZeit);
        }

        Matcher matcher = DATUM_ZEIT.matcher(roh);
        if (!matcher.matches()) {
            return null;
        }
        try {
            int tag = Integer.parseInt(matcher.group(1));
            int monat = Integer.parseInt(matcher.group(2));
            String jahrText = matcher.group(3);
            int jahr = jahrText.length() == 2
                    ? 2000 + Integer.parseInt(jahrText)
                    : Integer.parseInt(jahrText);
            LocalDate datum = LocalDate.of(jahr, monat, tag);

            LocalTime zeit = standardZeit;
            if (matcher.group(4) != null) {
                int stunde = Integer.parseInt(matcher.group(4));
                int minute = matcher.group(5) == null
                        ? 0 : Integer.parseInt(matcher.group(5));
                int sekunde = matcher.group(6) == null
                        ? 0 : Integer.parseInt(matcher.group(6));
                zeit = LocalTime.of(stunde, minute, sekunde);
            }
            return LocalDateTime.of(datum, zeit);
        } catch (DateTimeException e) {
            return null;
        }
    }

    /** 'Heute' und 'Morgen' stehen für 23:59 des jeweiligen Tages. */
    public static LocalDateTime parseEnde(String eingabe, LocalDate heute) {
        return parseDatumZeit(eingabe, heute, LocalTime.of(23, 59));
    }

    public static LocalDateTime parseEnde(String eingabe) {
        return parseEnde(eingabe, LocalDate.now());
    }

    /** Liest einen Zeitpunkt mit expliziter Uhrzeit für einen nicht ganztägigen Termin. */
    public static LocalDateTime zeitpunktMitUhrzeit(Scanner scanner, String frage,
                                                    LocalDateTime beginn,
                                                    String fehlerMeldung) {
        while (true) {
            String roh = line(scanner, frage, fehlerMeldung);
            LocalDate datum = beginn == null ? LocalDate.now() : beginn.toLocalDate();
            LocalTime zeit = parseZeit(roh);
            Matcher matcher = DATUM_ZEIT.matcher(roh);
            LocalDateTime zeitpunkt = null;
            if (zeit != null) {
                zeitpunkt = datum.atTime(zeit);
            } else if (matcher.matches() && matcher.group(4) != null) {
                zeitpunkt = parseDatumZeit(roh, datum, LocalTime.MIDNIGHT);
            } else if (roh.isEmpty() || roh.equalsIgnoreCase("auto")
                    || parseDatum(roh, datum) != null) {
                System.out.println("Für nicht ganztägige Termine ist eine Uhrzeit erforderlich.");
                continue;
            }
            if (zeitpunkt == null) {
                System.out.println(UNGUELTIGER_ZEITPUNKT);
                continue;
            }
            if (beginn != null && !zeitpunkt.isAfter(beginn)) {
                System.out.println(ENDE_VOR_BEGINN);
                continue;
            }
            return zeitpunkt;
        }
    }

    public static LocalDate parseDatum(String eingabe, LocalDate heute) {
        LocalDateTime zeitpunkt = parseDatumZeit(eingabe, heute, LocalTime.MIDNIGHT);
        return zeitpunkt == null ? null : zeitpunkt.toLocalDate();
    }

    public static LocalDate parseDatum(String eingabe) {
        return parseDatum(eingabe, LocalDate.now());
    }

    /** Fragt das Ende ab; 'Heute' und 'Morgen' sind erlaubt. */
    public static LocalDateTime ende(Scanner scanner, String frage,
                                      LocalDateTime begin, String fehlerMeldung) {
        return endeMitStandard(scanner, frage, begin, null, fehlerMeldung);
    }

    public static LocalDateTime endeMitStandard(Scanner scanner, String frage,
                                                LocalDateTime begin,
                                                LocalDateTime standard,
                                                String fehlerMeldung) {
        while (true) {
            String roh = line(scanner, frage, fehlerMeldung);
            LocalDateTime ende = roh.isEmpty() && standard != null
                    ? standard : parseEnde(roh);
            if (ende == null && !roh.isEmpty() && begin != null) {
                LocalTime zeit = parseZeit(roh);
                if (zeit != null) {
                    ende = LocalDateTime.of(begin.toLocalDate(), zeit);
                }
            }
            if (ende == null) {
                System.out.println(UNGUELTIGER_ZEITPUNKT);
                continue;
            }
            if (!ende.isAfter(begin)) {
                System.out.println(ENDE_VOR_BEGINN);
                continue;
            }
            return ende;
        }
    }

    /** Fragt ein Datum ab; 'Heute' und 'Morgen' sind erlaubt. */
    public static LocalDate datum(Scanner scanner, String frage,
                                  LocalDate standard, String fehlerMeldung) {
        while (true) {
            String roh = line(scanner, frage, fehlerMeldung);
            LocalDate datum = roh.isEmpty() && standard != null
                    ? standard : parseDatum(roh);
            if (datum == null) {
                System.out.println(UNGUELTIGES_DATUM);
                continue;
            }
            return datum;
        }
    }

    /** Fragt j/n ab; eine leere Eingabe übernimmt den alten Wert. */
    public static boolean ganztaegig(Scanner scanner, String frage,
                                     boolean standard, String fehlerMeldung) {
        while (true) {
            String roh = line(scanner, frage, fehlerMeldung);
            if (roh.isEmpty()) {
                return standard;
            }
            if (roh.equalsIgnoreCase("j") || roh.equalsIgnoreCase("ja")
                    || roh.equalsIgnoreCase("y")) {
                return true;
            }
            if (roh.equalsIgnoreCase("n") || roh.equalsIgnoreCase("nein")
                    || roh.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println(UNGUELTIGE_JA_NEIN_ANTWORT);
        }
    }

    /** Parst eine reine Uhrzeit; ohne Minuten/Sekunden werden diese auf 0 gesetzt. */
    public static LocalTime parseZeit(String eingabe) {
        if (eingabe == null) {
            return null;
        }
        Matcher matcher = ZEIT.matcher(eingabe.strip());
        if (!matcher.matches()) {
            return null;
        }
        try {
            int stunde = Integer.parseInt(matcher.group(1));
            int minute = matcher.group(2) == null
                    ? 0 : Integer.parseInt(matcher.group(2));
            int sekunde = matcher.group(3) == null
                    ? 0 : Integer.parseInt(matcher.group(3));
            return LocalTime.of(stunde, minute, sekunde);
        } catch (DateTimeException e) {
            return null;
        }
    }

    /**
     * 'heute' und 'morgen' stehen beim Beginn für die nächste volle Stunde
     * am jeweiligen Tag. Ein Datum ohne Uhrzeit beginnt um 00:00; eine reine
     * Uhrzeit bezieht sich auf heute.
     */
    public static LocalDateTime parseBeginn(String eingabe, LocalDateTime jetzt) {
        if (eingabe == null || jetzt == null) {
            return null;
        }
        String roh = eingabe.strip();
        LocalTime naechsteStunde = naechsteVolleStunde(jetzt).toLocalTime();
        if (roh.equalsIgnoreCase("heute")) {
            return LocalDateTime.of(jetzt.toLocalDate(), naechsteStunde);
        }
        if (roh.equalsIgnoreCase("morgen")) {
            return LocalDateTime.of(jetzt.toLocalDate().plusDays(1), naechsteStunde);
        }

        LocalDateTime mitDatum = parseDatumZeit(
                roh, jetzt.toLocalDate(), LocalTime.MIDNIGHT);
        if (mitDatum != null) {
            return mitDatum;
        }
        LocalTime zeit = parseZeit(roh);
        return zeit == null ? null : LocalDateTime.of(jetzt.toLocalDate(), zeit);
    }

    /**
     * Der Beginn ist standardmässig eine eigene Eingabe. Eine leere Eingabe
     * übernimmt nur bei der Änderung den alten Wert; 'auto' setzt explizit
     * die nächste volle Stunde.
     */
    public static LocalDateTime begin(Scanner scanner, String frage,
                                      LocalDateTime standard,
                                      String fehlerMeldung) {
        while (true) {
            String roh = line(scanner, frage, fehlerMeldung);
            if (roh.isEmpty()) {
                if (standard != null) {
                    return standard;
                }
                System.out.println("Bitte einen Beginn eingeben (oder 'auto').");
                continue;
            }
            if (roh.equalsIgnoreCase("auto")) {
                return naechsteVolleStunde();
            }
            LocalDateTime beginn = parseBeginn(roh, LocalDateTime.now());
            if (beginn == null) {
                System.out.println(UNGUELTIGER_ZEITPUNKT);
                continue;
            }
            return beginn;
        }
    }

    public static String meldungEndeVorBeginn() {
        return ENDE_VOR_BEGINN;
    }
}
