package kalenderanwendungtest;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.appointment_management.TerminAenderung;
import kalenderanwendung.appointment_management.TerminEingabe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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

/** Tests der Eingabe für das Ändern eines Termins, ohne Spring oder Datenbank. */
@ResourceLock("SYSTEM_OUT")
@Timeout(5)
class TerminAenderungTest {

    private static final LocalDateTime BEGINN =
            LocalDateTime.of(2026, 11, 12, 10, 0);
    private static final LocalDateTime ENDE = BEGINN.plusHours(1);

    private final TerminAenderung aenderung = new TerminAenderung();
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

    private Termin aktuellerTermin() {
        Termin termin = new Termin("owner@example.com", "Alter Titel",
                BEGINN, ENDE, "Alte Notiz", List.of("Anna"));
        termin.setId(42);
        return termin;
    }

    private Termin aendern(String... zeilen) {
        String input = String.join("\n", zeilen) + "\n";
        try (Scanner scanner = new Scanner(input)) {
            return aenderung.aendere(scanner, aktuellerTermin());
        }
    }

    private String ausgabeText() {
        return ausgabe.toString(StandardCharsets.UTF_8);
    }

    @Test
    void leereEingabenBehaltenDieUebrigenAltenWerte() {
        Termin ergebnis = aendern("", "n", "12.11.2026 10:00", "", "", "");
        assertAll(
                () -> assertEquals("owner@example.com", ergebnis.getTerminOwner()),
                () -> assertEquals(42, ergebnis.getId()),
                () -> assertEquals("Alter Titel", ergebnis.getTitel()),
                () -> assertEquals(BEGINN, ergebnis.getBegin()),
                () -> assertEquals(ENDE, ergebnis.getEnd()),
                () -> assertEquals(LocalDate.of(2026, 11, 12), ergebnis.getDate()),
                () -> assertEquals("Alte Notiz", ergebnis.getNotiz()),
                () -> assertEquals(List.of("Anna"), ergebnis.getTeilnehmer()),
                () -> assertFalse(ergebnis.isGanztaegig()));
    }

    @Test
    void uebernimmtAlleNeuenWerteAusserDemOwner() {
        Termin ergebnis = aendern("Neuer Titel", "n", "13.11.2026 12:00",
                "13.11.2026 13:00", "Neue Notiz", "Ben, Cem");
        assertAll(
                () -> assertEquals("owner@example.com", ergebnis.getTerminOwner()),
                () -> assertEquals("Neuer Titel", ergebnis.getTitel()),
                () -> assertEquals(LocalDateTime.of(2026, 11, 13, 12, 0), ergebnis.getBegin()),
                () -> assertEquals(LocalDateTime.of(2026, 11, 13, 13, 0), ergebnis.getEnd()),
                () -> assertEquals(LocalDate.of(2026, 11, 13), ergebnis.getDate()),
                () -> assertEquals("Neue Notiz", ergebnis.getNotiz()),
                () -> assertEquals(List.of("Ben", "Cem"), ergebnis.getTeilnehmer()));
    }

    @Test
    void zeigtDenOwnerAlsUnveraenderlichAn() {
        aendern("", "n", "12.11.2026 10:00", "", "", "");
        assertTrue(ausgabeText().contains(
                "Termin-Owner (unveränderlich): owner@example.com"));
    }

    @Test
    void fragtBeiEndeVorOderGleichBeginnErneut() {
        Termin ergebnis = aendern("", "n", "12.11.2026 10:00", "12.11.2026 09:00",
                "12.11.2026 10:00", "12.11.2026 11:00", "", "");
        assertAll(
                () -> assertEquals(ENDE, ergebnis.getEnd()),
                () -> assertTrue(ausgabeText().contains(
                        "Das Ende muss nach dem Beginn liegen.")));
    }

    @Test
    void autoSetztDenBeginnAufDieNaechsteVolleStunde() {
        Termin ergebnis = aendern("", "n", "auto", "Morgen", "", "");

        assertAll(
                () -> assertEquals(0, ergebnis.getBegin().getMinute()),
                () -> assertTrue(ergebnis.getBegin().isAfter(LocalDateTime.now())),
                () -> assertEquals(LocalDate.now().plusDays(1).atTime(23, 59),
                        ergebnis.getEnd()));
    }

    @Test
    void leererBeginnBehaeltDenAltenWert() {
        Termin ergebnis = aendern("", "n", "", "Morgen", "", "");

        assertEquals(BEGINN, ergebnis.getBegin());
    }

    @Test
    void ganztägigSetztBeginn0000UndEnde2359() {
        Termin ergebnis = aendern("", "j", "", "Heute", "", "");

        assertAll(
                () -> assertTrue(ergebnis.isGanztaegig()),
                () -> assertEquals(LocalDate.now().atStartOfDay(), ergebnis.getBegin()),
                () -> assertEquals(LocalDate.now().atTime(23, 59), ergebnis.getEnd()));
    }

    @Test
    void akzeptiertMorgenAlsEndeBeiNormalemTermin() {
        Termin ergebnis = aendern("", "n", "", "Morgen", "", "");

        assertEquals(LocalDate.now().plusDays(1).atTime(23, 59), ergebnis.getEnd());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5})
    void brichtBeiEingabeendeInJederEingabephaseAb(int vorhandeneZeilen) {
        String[] vollstaendig = {"", "n", "", "Morgen", "", ""};
        String input = vorhandeneZeilen == 0 ? ""
                : String.join("\n",
                        java.util.Arrays.copyOf(vollstaendig, vorhandeneZeilen)) + "\n";
        try (Scanner scanner = new Scanner(input)) {
            assertThrows(IllegalStateException.class,
                    () -> aenderung.aendere(scanner, aktuellerTermin()));
        }
    }

    @Test
    void laesstScannerFuerDasMenueGeoeffnet() {
        String input = String.join("\n", "", "n", "", "Morgen", "", "", "MENUE") + "\n";
        try (Scanner scanner = new Scanner(input)) {
            aenderung.aendere(scanner, aktuellerTermin());
            assertEquals("MENUE", scanner.nextLine());
        }
    }

    @Test
    void naechsteVolleStundeRundetImmerAuf() {
        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 22, 11, 0),
                        TerminEingabe.naechsteVolleStunde(
                                LocalDateTime.of(2026, 11, 22, 10, 15))),
                () -> assertEquals(LocalDateTime.of(2026, 11, 22, 11, 0),
                        TerminEingabe.naechsteVolleStunde(
                                LocalDateTime.of(2026, 11, 22, 10, 0))));
    }

    @ParameterizedTest
    @CsvSource({
            "5.11.26, 2026-11-05T00:00",
            "05.11.2026, 2026-11-05T00:00",
            "5.11.2026, 2026-11-05T00:00",
            "05.11.26, 2026-11-05T00:00",
            "5.11.26 9, 2026-11-05T09:00",
            "5.11.26 09, 2026-11-05T09:00",
            "05.11.2026 14, 2026-11-05T14:00",
            "5.11.26 9:5, 2026-11-05T09:05",
            "05.11.2026 14:30, 2026-11-05T14:30",
            "5.11.2026 9:05:07, 2026-11-05T09:05:07",
            "5.11.26 9:5:7, 2026-11-05T09:05:07"
    })
    void parseBeginnAkzeptiertFlexibleDatumsUndZeitformate(String eingabe,
                                                           String erwartet) {
        assertEquals(LocalDateTime.parse(erwartet),
                TerminEingabe.parseBeginn(eingabe,
                        LocalDateTime.of(2026, 11, 22, 10, 15)));
    }

    @ParameterizedTest
    @CsvSource({
            "9, 2026-11-22T09:00",
            "09, 2026-11-22T09:00",
            "9:5, 2026-11-22T09:05",
            "09:05, 2026-11-22T09:05",
            "9:5:7, 2026-11-22T09:05:07"
    })
    void parseBeginnAkzeptiertReineUhrzeiten(String eingabe, String erwartet) {
        assertEquals(LocalDateTime.parse(erwartet),
                TerminEingabe.parseBeginn(eingabe,
                        LocalDateTime.of(2026, 11, 22, 10, 15)));
    }

    @Test
    void reineUhrzeitBeimEndeBeziehtSichAufDenBeginnTag() {
        Termin ergebnis = aendern("", "n", "12.11.2026 10:00", "11", "", "");

        assertEquals(LocalDateTime.of(2026, 11, 12, 11, 0), ergebnis.getEnd());
    }

    @Test
    void reineUhrzeitBeimBeginnBeziehtSichAufHeute() {
        LocalDate heute = LocalDate.now();
        Termin ergebnis = aendern("", "n", "9", "10", "", "");

        assertAll(
                () -> assertEquals(heute.atTime(9, 0), ergebnis.getBegin()),
                () -> assertEquals(heute.atTime(10, 0), ergebnis.getEnd()));
    }

    @Test
    void akzeptiertSekundenUndEinzelneMinuten() {
        Termin ergebnis = aendern("", "n",
                "13.11.26 9:5:7", "13.11.26 10:5:7", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 13, 9, 5, 7),
                        ergebnis.getBegin()),
                () -> assertEquals(LocalDateTime.of(2026, 11, 13, 10, 5, 7),
                        ergebnis.getEnd()));
    }

    @Test
    void datumOhneUhrzeitBeimBeginnErgibt0000() {
        Termin ergebnis = aendern("", "n", "13.11.26", "14", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 13, 0, 0),
                        ergebnis.getBegin()),
                () -> assertEquals(LocalDateTime.of(2026, 11, 13, 14, 0),
                        ergebnis.getEnd()));
    }

    @Test
    void datumOhneUhrzeitBeimEndeErgibt2359() {
        Termin ergebnis = aendern("", "n", "12.11.2026 10:00",
                "13.11.26", "", "");

        assertEquals(LocalDateTime.of(2026, 11, 13, 23, 59), ergebnis.getEnd());
    }

    @Test
    void fragtBeiUngueltigerReinerUhrzeitBeimBeginnErneut() {
        Termin ergebnis = aendern("", "n", "24",
                "12.11.2026 10:00", "11", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 12, 10, 0),
                        ergebnis.getBegin()),
                () -> assertEquals(LocalDateTime.of(2026, 11, 12, 11, 0),
                        ergebnis.getEnd()),
                () -> assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt.")));
    }

    @Test
    void fragtBeiUngueltigemDatumMitUhrzeitBeimBeginnErneut() {
        Termin ergebnis = aendern("", "n", "31.04.26 10:00",
                "12.11.2026 10:00", "11", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 12, 10, 0),
                        ergebnis.getBegin()),
                () -> assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt.")));
    }

    @Test
    void fragtBeiEndeGleichBeginnMitReinerUhrzeitErneut() {
        Termin ergebnis = aendern("", "n", "12.11.2026 10:00",
                "10", "11", "", "");

        assertAll(
                () -> assertEquals(LocalDateTime.of(2026, 11, 12, 11, 0),
                        ergebnis.getEnd()),
                () -> assertTrue(ausgabeText().contains(
                        "Das Ende muss nach dem Beginn liegen.")));
    }

    @Test
    void datumOhneUhrzeitWirdBeimEndeAuf2359Gesetzt() {
        assertEquals(LocalDateTime.of(2026, 11, 26, 23, 59),
                TerminEingabe.parseEnde("26.11.26",
                        LocalDate.of(2026, 11, 22)));
    }

    @Test
    void parseEndeErkenntHeuteUndMorgenUnabhaengigVonDerGrossschreibung() {
        LocalDate heute = LocalDate.of(2026, 11, 22);
        assertAll(
                () -> assertEquals(heute.atTime(23, 59),
                        TerminEingabe.parseEnde("HeUTE", heute)),
                () -> assertEquals(heute.plusDays(1).atTime(23, 59),
                        TerminEingabe.parseEnde("morgen", heute)));
    }
}
