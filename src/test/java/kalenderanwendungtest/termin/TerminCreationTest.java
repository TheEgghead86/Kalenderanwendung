package kalenderanwendungtest.termin;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.appointment_management.TerminCreation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.Assertions;

/** Tests der öffentlichen Eingabeschnittstelle, ohne Spring oder Datenbank. */
@ResourceLock("SYSTEM_OUT")
@Timeout(5)
class TerminCreationTest {
    private static final String BEGINN = "12.11.2026 10:00";
    private static final String ENDE = "12.11.2026 11:00";
    private final TerminCreation creation = new TerminCreation();
    private PrintStream originalOut;
    private PrintStream testOut;
    private ByteArrayOutputStream ausgabe;

    @BeforeEach
    void leiteAusgabeUm() {
        originalOut = System.out;
        ausgabe = new ByteArrayOutputStream();
        testOut = new PrintStream(ausgabe, true, StandardCharsets.UTF_8);
        System.setOut(testOut);
    }

    @AfterEach
    void stelleAusgabeWiederHer() {
        System.setOut(originalOut);
        testOut.close();
    }

    private String eingabe(String... zeilen) {
        // Ein zusätzliches Newline erhält auch eine letzte leere Eingabezeile.
        return String.join("\n", zeilen) + "\n";
    }

    private Termin erstellen(String... zeilen) {
        try (Scanner scanner = new Scanner(eingabe(zeilen))) {
            return creation.create(scanner, "owner@example.com");
        }
    }

    private String ausgabeText() {
        return ausgabe.toString(StandardCharsets.UTF_8);
    }

    @Test
    void uebernimmtAlleEingegebenenDaten() {
        Termin t = erstellen("Besprechung", BEGINN, ENDE, "Raum 2", "Anna, Ben");
        Assertions.assertAll(
                () ->  Assertions.assertEquals("Besprechung", t.getTitel()),
                () ->  Assertions.assertEquals("owner@example.com", t.getTerminOwner()),
                () ->  Assertions.assertEquals(LocalDateTime.of(2026, 11, 12, 10, 0), t.getBegin()),
                () ->  Assertions.assertEquals(LocalDateTime.of(2026, 11, 12, 11, 0), t.getEnd()),
                () ->  Assertions.assertEquals(LocalDate.of(2026, 11, 12), t.getDate()),
                () ->  Assertions.assertEquals("Raum 2", t.getNotiz()),
                () ->  Assertions.assertEquals(List.of("Anna", "Ben"), t.getTeilnehmer()));
    }

    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = {" ", "\t", "\n", "\u2003"})
    void lehntFehlendenOderLeerenBesitzerVorDerEingabeAb(String owner) {
        try (Scanner scanner = new Scanner("unverbrauchte Eingabe\n")) {
            Assertions.assertThrows(IllegalArgumentException.class, () -> creation.create(scanner, owner));
            Assertions.assertEquals("unverbrauchte Eingabe", scanner.nextLine());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t", "\u2003"})
    void fragtNachLeeremTitelErneut(String ungueltig) {
        Termin t = erstellen(ungueltig, "Gültiger Titel", BEGINN, ENDE, "", "");
        Assertions.assertEquals("Gültiger Titel", t.getTitel());
        Assertions.assertTrue(ausgabeText().contains("Die Eingabe darf nicht leer sein."));
    }

    @Test
    void akzeptiertTitelErstNachMehrerenLeerenVersuchen() {
        Termin t = erstellen("", " ", "\t", "Titel", BEGINN, ENDE, "", "");
        Assertions.assertEquals("Titel", t.getTitel());
    }

    @Test
    void entferntAeusserenWhitespaceUndErhaeltInnereLeerzeichen() {
        Termin t = erstellen("\u2003 Team  Meeting \t", " " + BEGINN + " ",
                "\t" + ENDE + " ", "  Notiz  mit Abstand  ", "  Anna , Ben  ");
        Assertions.assertEquals("Team  Meeting", t.getTitel());
        Assertions.assertEquals("Notiz  mit Abstand", t.getNotiz());
        Assertions.assertEquals(List.of("Anna", "Ben"), t.getTeilnehmer());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "kein Datum", "", "2026-11-12 10:00", "12/11/2026 10:00",
            "12.11.2026", "12.11.2026 10:00:00", "1.11.2026 10:00",
            "12.1.2026 10:00", "12.11.2026 9:00", "31.04.2026 10:00",
            "29.02.2026 10:00", "00.11.2026 10:00", "12.00.2026 10:00",
            "12.13.2026 10:00", "12.11.2026 24:00", "12.11.2026 10:60"
    })
    void fragtNachUngueltigemBeginnErneut(String ungueltig) {
        Termin t = erstellen("Titel", ungueltig, BEGINN, ENDE, "", "");
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 12, 10, 0), t.getBegin());
        Assertions.assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt."));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "kein Datum", "", "2026-11-12 11:00", "12/11/2026 11:00",
            "12.11.2026", "12.11.2026 11:00:00", "31.04.2026 11:00",
            "29.02.2026 11:00", "12.11.2026 24:00", "12.11.2026 11:60"
    })
    void fragtNachUngueltigemEndeErneut(String ungueltig) {
        Termin t = erstellen("Titel", BEGINN, ungueltig, ENDE, "", "");
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 12, 11, 0), t.getEnd());
        Assertions.assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12.11.2026 10:00", "12.11.2026 09:59", "11.11.2026 23:59"})
    void fragtBeiEndeVorOderGleichBeginnErneut(String zuFrueh) {
        Termin t = erstellen("Titel", BEGINN, zuFrueh, ENDE, "", "");
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 12, 11, 0), t.getEnd());
        Assertions.assertTrue(ausgabeText().contains("Das Ende muss nach dem Beginn liegen."));
    }

    @Test
    void verarbeitetGemischteFehleingabenBisZumGueltigenZeitraum() {
        Termin t = erstellen("Titel", "falsch", "31.02.2026 10:00", BEGINN,
                "falsch", BEGINN, "12.11.2026 09:00", ENDE, "", "");
        Assertions.assertTrue(t.getEnd().isAfter(t.getBegin()));
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 12, 11, 0), t.getEnd());
    }

    @ParameterizedTest
    @CsvSource({
            "28.02.2028 23:59,29.02.2028 00:00,2028-02-28T23:59,2028-02-29T00:00",
            "29.02.2028 10:00,29.02.2028 11:00,2028-02-29T10:00,2028-02-29T11:00",
            "31.12.2026 23:59,01.01.2027 00:00,2026-12-31T23:59,2027-01-01T00:00",
            "30.04.2026 23:59,01.05.2026 00:00,2026-04-30T23:59,2026-05-01T00:00",
            "12.11.2026 10:00,12.11.2026 10:01,2026-11-12T10:00,2026-11-12T10:01"
    })
    void akzeptiertGueltigeGrenzzeiten(String beginn, String ende, String erwartetBegin, String erwartetEnde) {
        Termin t = erstellen("Titel", beginn, ende, "", "");
        Assertions.assertEquals(LocalDateTime.parse(erwartetBegin), t.getBegin());
        Assertions.assertEquals(LocalDateTime.parse(erwartetEnde), t.getEnd());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "\u2003"})
    void erlaubtLeereBeschreibung(String beschreibung) {
        Assertions.assertEquals("", erstellen("Titel", BEGINN, ENDE, beschreibung, "").getNotiz());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", ",", ",,,", " , , \t,"})
    void erzeugtBeiLeererTeilnehmereingabeEineLeereListe(String namen) {
        Assertions.assertTrue(erstellen("Titel", BEGINN, ENDE, "", namen).getTeilnehmer().isEmpty());
    }

    @Test
    void entferntLeereTeilnehmerUndWhitespace() {
        Termin t = erstellen("Titel", BEGINN, ENDE, "", ", Anna, , Ben ,\t, Cem,,");
        Assertions.assertEquals(List.of("Anna", "Ben", "Cem"), t.getTeilnehmer());
    }

    @Test
    void behaeltTeilnehmerreihenfolgeUndDoppelteNamenBei() {
        Termin t = erstellen("Titel", BEGINN, ENDE, "", "Ben,Anna,Ben");
        Assertions.assertEquals(List.of("Ben", "Anna", "Ben"), t.getTeilnehmer());
    }

    @Test
    void uebernimmtUmlauteUndMehrteiligeNamen() {
        Termin t = erstellen("Ärztliche Rücksprache", BEGINN, ENDE,
                "Grüße aus Köln", "Jörg Müller, Zoë Weiß");
        Assertions.assertEquals("Ärztliche Rücksprache", t.getTitel());
        Assertions.assertEquals("Grüße aus Köln", t.getNotiz());
        Assertions.assertEquals(List.of("Jörg Müller", "Zoë Weiß"), t.getTeilnehmer());
    }

    @Test
    void teilnehmerlisteIstUnveraenderbar() {
        Termin t = erstellen("Titel", BEGINN, ENDE, "", "Anna");
        Assertions.assertThrows(UnsupportedOperationException.class, () -> t.getTeilnehmer().clear());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4})
    void brichtBeiEingabeendeInJederEingabephaseAb(int vorhandeneZeilen) {
        String[] vollstaendig = {"Titel", BEGINN, ENDE, "Notiz", "Anna"};
        String input = vorhandeneZeilen == 0 ? ""
                : String.join("\n", java.util.Arrays.copyOf(vollstaendig, vorhandeneZeilen)) + "\n";
        try (Scanner scanner = new Scanner(input)) {
            Assertions.assertThrows(IllegalStateException.class, () -> creation.create(scanner, "Besitzer"));
            Assertions.assertFalse(ausgabeText().contains("Terminobjekt wird erstellt:"));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"\n", "Titel\nfalsch\n", "Titel\n12.11.2026 10:00\n12.11.2026 10:00\n"})
    void brichtAuchBeiEingabeendeNachFehleingabeAb(String input) {
        try (Scanner scanner = new Scanner(input)) {
            Assertions.assertThrows(IllegalStateException.class, () -> creation.create(scanner, "Besitzer"));
        }
    }

    @Test
    void laesstScannerFuerDasMenueGeoeffnetUndVerbrauchtKeineWeitereZeile() {
        try (Scanner scanner = new Scanner(eingabe("Titel", BEGINN, ENDE, "", "", "MENUE"))) {
            creation.create(scanner, "Besitzer");
            Assertions.assertEquals("MENUE", scanner.nextLine());
        }
    }

    @Test
    void kannMitDemselbenScannerMehrereTermineErstellen() {
        String input = eingabe("Erster", BEGINN, ENDE, "Notiz 1", "Anna")
                + eingabe("Zweiter", BEGINN, ENDE, "Notiz 2", "Ben");
        try (Scanner scanner = new Scanner(input)) {
            Termin erster = creation.create(scanner, "Owner 1");
            Termin zweiter = creation.create(scanner, "Owner 2");
            Assertions.assertNotSame(erster, zweiter);
            Assertions.assertEquals("Erster", erster.getTitel());
            Assertions.assertEquals("Zweiter", zweiter.getTitel());
            Assertions.assertEquals("Owner 1", erster.getTerminOwner());
            Assertions.assertEquals("Owner 2", zweiter.getTerminOwner());
            Assertions.assertEquals(List.of("Anna"), erster.getTeilnehmer());
            Assertions.assertEquals(List.of("Ben"), zweiter.getTeilnehmer());
        }
    }
}
