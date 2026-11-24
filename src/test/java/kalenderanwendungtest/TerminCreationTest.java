package kalenderanwendungtest;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.appointment_management.TerminCreation;
import kalenderanwendung.appointment_management.TerminEingabe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests der öffentlichen Eingabeschnittstelle, ohne Spring oder Datenbank. */
@ResourceLock("SYSTEM_OUT")
@Timeout(5)
class TerminCreationTest {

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

    private String morgenVormittag() {
        return TerminEingabe.FORMAT.format(LocalDate.now().plusDays(1).atTime(10, 0));
    }

    private String morgenAbend() {
        return TerminEingabe.FORMAT.format(LocalDate.now().plusDays(1).atTime(18, 0));
    }

    @Test
    void uebernimmtAlleEingegebenenDaten() {
        Termin termin = erstellen("Besprechung", "n", morgenVormittag(), morgenAbend(), "Raum 2", "Anna, Ben");

        assertAll(
                () -> assertEquals("Besprechung", termin.getTitel()),
                () -> assertEquals("owner@example.com", termin.getTerminOwner()),
                () -> assertEquals(0, termin.getBegin().getMinute()),
                () -> assertEquals(0, termin.getBegin().getSecond()),
                () -> assertTrue(termin.getBegin().isAfter(LocalDateTime.now())),
                () -> assertEquals(TerminEingabe.parseEnde(morgenAbend()), termin.getEnd()),
                () -> assertEquals("Raum 2", termin.getNotiz()),
                () -> assertEquals(List.of("Anna", "Ben"), termin.getTeilnehmer()),
                () -> assertFalse(termin.isGanztaegig()));
    }

    @Test
    void autoSetztDenBeginnAufDieNaechsteVolleStunde() {
        Termin termin = erstellen("Titel", "n", "auto", morgenAbend(), "", "");

        assertAll(
                () -> assertEquals(0, termin.getBegin().getMinute()),
                () -> assertTrue(termin.getBegin().isAfter(LocalDateTime.now().minusHours(1))),
                () -> assertTrue(termin.getBegin().isBefore(LocalDateTime.now().plusHours(2))));
    }

    @Test
    void fragtBeiLeeremBeginnErneut() {
        Termin termin = erstellen("Titel", "n", "", morgenVormittag(), morgenAbend(), "", "");

        assertAll(
                () -> assertEquals(TerminEingabe.parseEnde(morgenVormittag()), termin.getBegin()),
                () -> assertTrue(ausgabeText().contains(
                        "Bitte einen Beginn eingeben (oder 'auto'")));
    }

    @Test
    void akzeptiertFlexibleDatumsUndZeitformate() {
        Termin termin = erstellen("Titel", "n", "25.11.26 9", "26.11.26 10", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 25, 9, 0),
                        termin.getBegin()),
                () -> assertEquals(LocalDateTime.of(2026, 11, 26, 10, 0),
                        termin.getEnd()));
    }

    @Test
    void reineUhrzeitBeimEndeBeziehtSichAufDenBeginnTag() {
        Termin termin = erstellen("Titel", "n", "25.11.26 15", "16", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 25, 15, 0),
                        termin.getBegin()),
                () -> assertEquals(LocalDateTime.of(2026, 11, 25, 16, 0),
                        termin.getEnd()));
    }

    @Test
    void reineUhrzeitBeimBeginnBeziehtSichAufHeute() {
        LocalDate heute = LocalDate.now();
        Termin termin = erstellen("Titel", "n", "9", "10", "", "");

        assertAll(
                () -> assertEquals(heute.atTime(9, 0), termin.getBegin()),
                () -> assertEquals(heute.atTime(10, 0), termin.getEnd()));
    }

    @Test
    void akzeptiertSekundenUndEinzelneMinuten() {
        Termin termin = erstellen("Titel", "n",
                "25.11.26 9:5:7", "25.11.26 10:5:7", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 25, 9, 5, 7),
                        termin.getBegin()),
                () -> assertEquals(LocalDateTime.of(2026, 11, 25, 10, 5, 7),
                        termin.getEnd()));
    }

    @Test
    void datumOhneUhrzeitBeimEndeErgibt2359() {
        Termin termin = erstellen("Titel", "n", "25.11.26 9", "26.11.26", "", "");

        assertEquals(LocalDateTime.of(2026, 11, 26, 23, 59), termin.getEnd());
    }

    @Test
    void fragtBeiUngueltigerReinerUhrzeitBeimBeginnErneut() {
        Termin termin = erstellen("Titel", "n", "24",
                "25.11.26 9", "26.11.26", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 25, 9, 0),
                        termin.getBegin()),
                () -> assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt.")));
    }

    @Test
    void fragtBeiUngueltigemDatumMitUhrzeitBeimBeginnErneut() {
        Termin termin = erstellen("Titel", "n", "31.04.26 10:00",
                "25.11.26 9", "26.11.26", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 25, 9, 0),
                        termin.getBegin()),
                () -> assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt.")));
    }

    @Test
    void fragtBeiEndeGleichBeginnErneut() {
        Termin termin = erstellen("Titel", "n", "25.11.26 10",
                "10", "25.11.26 11", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 25, 11, 0),
                        termin.getEnd()),
                () -> assertTrue(ausgabeText().contains(
                        "Das Ende muss nach dem Beginn liegen.")));
    }

    @Test
    void fragtBeiUngueltigerReinerUhrzeitBeimEndeErneut() {
        Termin termin = erstellen("Titel", "n", "25.11.26 9",
                "9:60", "10", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 25, 10, 0),
                        termin.getEnd()),
                () -> assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt.")));
    }

    @Test
    void expliziterBeginnMitHeuteNutztDieNaechsteVolleStunde() {
        Termin termin = erstellen("Titel", "n", "heute", "Morgen", "", "");

        assertAll(
                () -> assertEquals(LocalDate.now(), termin.getBegin().toLocalDate()),
                () -> assertEquals(0, termin.getBegin().getMinute()));
    }

    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = {" ", "\t", "\n", "\u2003"})
    void lehntFehlendenOderLeerenBesitzerVorDerEingabeAb(String owner) {
        try (Scanner scanner = new Scanner("unverbrauchte Eingabe\n")) {
            assertThrows(IllegalArgumentException.class, () -> creation.create(scanner, owner));
            assertEquals("unverbrauchte Eingabe", scanner.nextLine());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t", "\u2003"})
    void fragtNachLeeremTitelErneut(String ungueltig) {
        Termin termin = erstellen(ungueltig, "Gültiger Titel", "n", morgenVormittag(), morgenAbend(), "", "");
        assertEquals("Gültiger Titel", termin.getTitel());
        assertTrue(ausgabeText().contains("Die Eingabe darf nicht leer sein."));
    }

    @Test
    void entferntAeusserenWhitespaceUndErhaeltInnereLeerzeichen() {
        Termin termin = erstellen("\u2003 Team  Meeting \t", "n", morgenVormittag(), morgenAbend(),
                "  Notiz  mit Abstand  ", "  Anna , Ben  ");
        assertAll(
                () -> assertEquals("Team  Meeting", termin.getTitel()),
                () -> assertEquals("Notiz  mit Abstand", termin.getNotiz()),
                () -> assertEquals(List.of("Anna", "Ben"), termin.getTeilnehmer()));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "kein Datum", "2026-11-12 10:00", "12/11/2026 10:00",
            "31.04.2026 10:00", "29.02.2026 10:00",
            "00.11.2026 10:00", "12.00.2026 10:00", "12.13.2026 10:00",
            "12.11.2026 24", "12.11.2026 24:00", "12.11.2026 10:60",
            "12.11.2026 10:60:60"
    })
    void fragtNachUngueltigemEndeErneut(String ungueltig) {
        Termin termin = erstellen("Titel", "n", morgenVormittag(), ungueltig, morgenAbend(), "", "");
        assertAll(
                () -> assertEquals(TerminEingabe.parseEnde(morgenAbend()), termin.getEnd()),
                () -> assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt.")));
    }

    @Test
    void akzeptiertMorgenAlsEndeNurBeiExpliziterEingabe() {
        Termin termin = erstellen("Titel", "n", morgenVormittag(), "Morgen", "", "");

        assertEquals(LocalDate.now().plusDays(1).atTime(23, 59), termin.getEnd());
    }

    @Test
    void fragtBeiEndeVorBeginnErneut() {
        String gestern = TerminEingabe.FORMAT.format(LocalDate.now().minusDays(1).atTime(10, 0));
        Termin termin = erstellen("Titel", "n", morgenVormittag(), gestern, morgenAbend(), "", "");

        assertAll(
                () -> assertEquals(TerminEingabe.parseEnde(morgenAbend()), termin.getEnd()),
                () -> assertTrue(ausgabeText().contains("Das Ende muss nach dem Beginn liegen.")));
    }

    @Test
    void ganztägigSetztBeginn0000UndEnde2359() {
        Termin termin = erstellen("Titel", "j", morgenVormittag(), "Heute", "", "");

        assertAll(
                () -> assertTrue(termin.isGanztaegig()),
                () -> assertEquals(LocalDate.now().atStartOfDay(), termin.getBegin()),
                () -> assertEquals(LocalDate.now().atTime(23, 59), termin.getEnd()));
    }

    @Test
    void ganztägigUebernimmtBeiLeeremDatumDenBeginn() {
        Termin termin = erstellen("Titel", "j", "13.11.2026 10:00", "", "", "");

        assertAll(
                () -> assertTrue(termin.isGanztaegig()),
                () -> assertEquals(LocalDateTime.of(2026, 11, 13, 0, 0), termin.getBegin()),
                () -> assertEquals(LocalDateTime.of(2026, 11, 13, 23, 59), termin.getEnd()));
    }

    @Test
    void fragtNachUngueltigerGanztägigAntwortErneut() {
        Termin termin = erstellen("Titel", "vielleicht", "j", morgenVormittag(), "Morgen", "", "");

        assertAll(
                () -> assertTrue(termin.isGanztaegig()),
                () -> assertTrue(ausgabeText().contains("Bitte 'j' oder 'n' eingeben.")));
    }

    @Test
    void fragtNachUngueltigemGanztägigDatumErneut() {
        Termin termin = erstellen("Titel", "j", morgenVormittag(), "ungueltig", "Morgen", "", "");

        assertAll(
                () -> assertTrue(termin.isGanztaegig()),
                () -> assertEquals(LocalDate.now().plusDays(1).atStartOfDay(), termin.getBegin()),
                () -> assertTrue(ausgabeText().contains("Ungültiges Datum.")));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5})
    void brichtBeiEingabeendeInJederEingabephaseAb(int vorhandeneZeilen) {
        String[] vollstaendig = {"Titel", "n", morgenVormittag(), morgenAbend(), "", ""};
        String input = vorhandeneZeilen == 0 ? ""
                : String.join("\n",
                        java.util.Arrays.copyOf(vollstaendig, vorhandeneZeilen)) + "\n";
        try (Scanner scanner = new Scanner(input)) {
            assertThrows(IllegalStateException.class, () -> creation.create(scanner, "Besitzer"));
            assertFalse(ausgabeText().contains("Terminobjekt wird erstellt:"));
        }
    }

    @Test
    void laesstScannerFuerDasMenueGeoeffnetUndVerbrauchtKeineWeitereZeile() {
        try (Scanner scanner = new Scanner(
                eingabe("Titel", "n", morgenVormittag(), morgenAbend(), "", "", "MENUE"))) {
            creation.create(scanner, "Besitzer");
            assertEquals("MENUE", scanner.nextLine());
        }
    }

    @Test
    void kannMitDemselbenScannerMehrereTermineErstellen() {
        String input = eingabe("Erster", "n", morgenVormittag(), morgenAbend(), "Notiz 1", "Anna")
                + eingabe("Zweiter", "j", morgenVormittag(), "Morgen", "Notiz 2", "Ben");
        try (Scanner scanner = new Scanner(input)) {
            Termin erster = creation.create(scanner, "Owner 1");
            Termin zweiter = creation.create(scanner, "Owner 2");
            assertAll(
                    () -> assertEquals("Erster", erster.getTitel()),
                    () -> assertFalse(erster.isGanztaegig()),
                    () -> assertEquals("Zweiter", zweiter.getTitel()),
                    () -> assertTrue(zweiter.isGanztaegig()),
                    () -> assertEquals(List.of("Anna"), erster.getTeilnehmer()),
                    () -> assertEquals(List.of("Ben"), zweiter.getTeilnehmer()));
        }
    }
}
