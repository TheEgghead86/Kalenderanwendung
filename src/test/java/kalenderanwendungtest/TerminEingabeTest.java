package kalenderanwendungtest;

import kalenderanwendung.appointment_management.TerminEingabe;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


/** Tests der flexiblen Datums- und Zeitparser. */
class TerminEingabeTest {

    private static final LocalDate HEUTE = LocalDate.of(2026, 11, 22);
    private static final LocalDateTime JETZT =
            LocalDateTime.of(2026, 11, 22, 10, 15);

    @ParameterizedTest
    @CsvSource({
            "5.11.26, 2026-11-05T00:00",
            "05.11.2026, 2026-11-05T00:00",
            "5.11.2026, 2026-11-05T00:00",
            "05.11.26, 2026-11-05T00:00",
            "5.1.26, 2026-01-05T00:00",
            "05.01.2026, 2026-01-05T00:00",
            "29.2.28, 2028-02-29T00:00",
            "1.1.00, 2000-01-01T00:00",
            "31.12.99, 2099-12-31T00:00"
    })
    void parseDatumZeitAkzeptiertDatumsvarianten(String eingabe,
                                                 String erwartet) {
        Assertions.assertEquals(LocalDateTime.parse(erwartet),
                TerminEingabe.parseDatumZeit(
                        eingabe, HEUTE, LocalTime.MIDNIGHT));
    }

    @ParameterizedTest
    @CsvSource({
            "5.11.26 9, 2026-11-05T09:00",
            "5.11.26 09, 2026-11-05T09:00",
            "05.11.2026 14, 2026-11-05T14:00",
            "5.11.26 9:5, 2026-11-05T09:05",
            "05.11.2026 09:05, 2026-11-05T09:05",
            "5.11.26 9:5:7, 2026-11-05T09:05:07",
            "05.11.2026 09:05:07, 2026-11-05T09:05:07",
            "5.11.26 0, 2026-11-05T00:00",
            "5.11.26 23:59, 2026-11-05T23:59",
            "5.11.26 23:59:59, 2026-11-05T23:59:59"
    })
    void parseDatumZeitAkzeptiertZeitvarianten(String eingabe,
                                               String erwartet) {
        Assertions.assertEquals(LocalDateTime.parse(erwartet),
                TerminEingabe.parseDatumZeit(
                        eingabe, HEUTE, LocalTime.MIDNIGHT));
    }

    @Test
    void parseDatumZeitNutztDieStandardzeitOhneUhrzeit() {
        LocalDate datum = LocalDate.of(2026, 11, 5);
        Assertions.assertAll(
                () -> Assertions.assertEquals(datum.atTime(0, 0),
                        TerminEingabe.parseDatumZeit(
                                "5.11.26", HEUTE, LocalTime.MIDNIGHT)),
                () -> Assertions.assertEquals(datum.atTime(23, 59),
                        TerminEingabe.parseDatumZeit(
                                "5.11.26", HEUTE, LocalTime.of(23, 59))));
    }

    @Test
    void parseDatumZeitLoestHeuteUndMorgenMitStandardzeitAuf() {
        Assertions.assertAll(
                () -> Assertions.assertEquals(HEUTE.atTime(23, 59),
                        TerminEingabe.parseDatumZeit(
                                "HeUTE", HEUTE, LocalTime.of(23, 59))),
                () -> Assertions.assertEquals(HEUTE.plusDays(1).atTime(23, 59),
                        TerminEingabe.parseDatumZeit(
                                "morgen", HEUTE, LocalTime.of(23, 59))));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "31.4.26", "29.2.26", "0.11.26", "5.0.26", "5.13.26",
            "5.11.26 24", "5.11.26 24:00", "5.11.26 10:60",
            "5.11.26 10:60:60", "5.11.26 9:5:60",
            "5.11", "5.11.26 9:", "5.11.26 9:5:",
            "2026-11-05", "05/11/2026", "kein Datum"
    })
    void parseDatumZeitLehntUngueltigeEingabenAb(String eingabe) {
        Assertions.assertNull(TerminEingabe.parseDatumZeit(
                eingabe, HEUTE, LocalTime.MIDNIGHT));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void parseDatumZeitLehntLeereEingabenAb(String eingabe) {
        Assertions.assertNull(TerminEingabe.parseDatumZeit(
                eingabe, HEUTE, LocalTime.MIDNIGHT));
    }

    @Test
    void parseDatumZeitLehntFehlendeBezugswerteAb() {
        Assertions.assertAll(
                () -> Assertions.assertNull(TerminEingabe.parseDatumZeit(
                        "5.11.26", null, LocalTime.MIDNIGHT)),
                () -> Assertions.assertNull(TerminEingabe.parseDatumZeit(
                        "5.11.26", HEUTE, null)));
    }

    @ParameterizedTest
    @CsvSource({
            "5.11.26, 2026-11-05",
            "05.11.2026, 2026-11-05",
            "5.11.2026, 2026-11-05",
            "05.11.26, 2026-11-05",
            "5.11.2026 14:30, 2026-11-05",
            "29.2.28, 2028-02-29"
    })
    void parseDatumAkzeptiertDatumsvarianten(String eingabe,
                                             String erwartet) {
        Assertions.assertEquals(LocalDate.parse(erwartet),
                TerminEingabe.parseDatum(eingabe, HEUTE));
    }

    @Test
    void parseDatumLoestHeuteUndMorgenAuf() {
        Assertions.assertAll(
                () -> Assertions.assertEquals(HEUTE,
                        TerminEingabe.parseDatum("heute", HEUTE)),
                () -> Assertions.assertEquals(HEUTE.plusDays(1),
                        TerminEingabe.parseDatum("MORGEN", HEUTE)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"31.4.26", "29.2.26", "5.13.26", "2026-11-05"})
    void parseDatumLehntUngueltigeEingabenAb(String eingabe) {
        Assertions.assertNull(TerminEingabe.parseDatum(eingabe, HEUTE));
    }

    @ParameterizedTest
    @CsvSource({
            "5.11.26, 2026-11-05T23:59",
            "05.11.2026, 2026-11-05T23:59",
            "5.11.26 9, 2026-11-05T09:00",
            "5.11.26 9:5:7, 2026-11-05T09:05:07",
            "heute, 2026-11-22T23:59",
            "MORGEN, 2026-11-23T23:59"
    })
    void parseEndeAkzeptiertDatumsUndZeitvarianten(String eingabe,
                                                   String erwartet) {
        Assertions.assertEquals(LocalDateTime.parse(erwartet),
                TerminEingabe.parseEnde(eingabe, HEUTE));
    }

    @ParameterizedTest
    @CsvSource({
            "5.11.26, 2026-11-05T00:00",
            "05.11.2026, 2026-11-05T00:00",
            "5.11.26 9, 2026-11-05T09:00",
            "05.11.2026 9:5, 2026-11-05T09:05",
            "5.11.2026 9:5:7, 2026-11-05T09:05:07",
            "9, 2026-11-22T09:00",
            "09, 2026-11-22T09:00",
            "9:5, 2026-11-22T09:05",
            "09:05, 2026-11-22T09:05",
            "9:5:7, 2026-11-22T09:05:07",
            "heute, 2026-11-22T11:00",
            "morgen, 2026-11-23T11:00"
    })
    void parseBeginnAkzeptiertDatumsUndZeitvarianten(String eingabe,
                                                     String erwartet) {
        Assertions.assertEquals(LocalDateTime.parse(erwartet),
                TerminEingabe.parseBeginn(eingabe, JETZT));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "24", "9:60", "9:5:60", "31.4.26", "5.11.26 24",
            "5.11.26 10:60", "2026-11-05", "kein Datum"
    })
    void parseBeginnLehntUngueltigeEingabenAb(String eingabe) {
        Assertions.assertNull(TerminEingabe.parseBeginn(eingabe, JETZT));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void parseBeginnLehntLeereEingabenAb(String eingabe) {
        Assertions.assertNull(TerminEingabe.parseBeginn(eingabe, JETZT));
    }

    @ParameterizedTest
    @CsvSource({
            "0, 00:00",
            "9, 09:00",
            "09, 09:00",
            "9:5, 09:05",
            "09:05, 09:05",
            "23:59, 23:59",
            "9:5:7, 09:05:07",
            "23:59:59, 23:59:59"
    })
    void parseZeitAkzeptiertVarianten(String eingabe, String erwartet) {
        Assertions.assertEquals(LocalTime.parse(erwartet),
                TerminEingabe.parseZeit(eingabe));
    }

    @ParameterizedTest
    @ValueSource(strings = {"24", "9:60", "9:5:60", "9:", ":5", "abc"})
    void parseZeitLehntUngueltigeEingabenAb(String eingabe) {
        Assertions.assertNull(TerminEingabe.parseZeit(eingabe));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void parseZeitLehntLeereEingabenAb(String eingabe) {
        Assertions.assertNull(TerminEingabe.parseZeit(eingabe));
    }

    @Test
    void naechsteVolleStundeRundetAuf() {
        Assertions.assertAll(
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 22, 11, 0),
                        TerminEingabe.naechsteVolleStunde(
                                LocalDateTime.of(2026, 11, 22, 10, 0))),
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 22, 11, 0),
                        TerminEingabe.naechsteVolleStunde(
                                LocalDateTime.of(2026, 11, 22, 10, 15))),
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 23, 0, 0),
                        TerminEingabe.naechsteVolleStunde(
                                LocalDateTime.of(2026, 11, 22, 23, 30))),
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 23, 0, 0),
                        TerminEingabe.naechsteVolleStunde(
                                LocalDateTime.of(2026, 11, 22, 23, 59, 59))));
    }

    @Test
    void naechsteVolleStundeLehntNullAb() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> TerminEingabe.naechsteVolleStunde(null));
    }
}
